package si.fri.macrocounter.ui.scanner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavBackStackEntry;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.snackbar.Snackbar;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import si.fri.macrocounter.R;
import si.fri.macrocounter.databinding.FragmentScannerBinding;
import si.fri.macrocounter.domain.BarcodeValidator;
import si.fri.macrocounter.ui.common.Ui;
import si.fri.macrocounter.ui.entry.AddEntryFragment;
import si.fri.macrocounter.ui.product.ProductFormFragment;

/**
 * Zaslon »Skener« (US-03): predogled kamere z okvirjem in polje za ročni vnos kode.
 * Dovoljenje CAMERA se zahteva šele, ko uporabnik tapne »Skeniraj« in se odpre ta zaslon.
 * Z argumentom {@code returnBarcode} (ponudba trgovca, US-09) vrne kodo prejšnjemu zaslonu.
 */
public class ScannerFragment extends Fragment {

    public static final String ARG_RETURN_BARCODE = "returnBarcode";
    /** Ključ v SavedStateHandle prejšnjega zaslona, pod katerim se vrne prebrana koda. */
    public static final String RESULT_BARCODE = "scannedBarcode";

    private FragmentScannerBinding binding;
    private ScannerViewModel viewModel;
    private ExecutorService cameraExecutor;
    private BarcodeAnalyzer analyzer;
    private boolean handled;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (binding == null) {
                    return;
                }
                if (Boolean.TRUE.equals(granted)) {
                    startCamera();
                } else {
                    showCameraDenied();
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentScannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ScannerViewModel.class);
        handled = false;

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                binding.progress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            handled = false;
            Ui.snackbar(binding.getRoot(), event);
        });
        viewModel.getResult().observe(getViewLifecycleOwner(), event -> {
            ScannerViewModel.LookupResult result = event.consume();
            if (result == null) {
                return;
            }
            Bundle args = new Bundle();
            args.putString(AddEntryFragment.ARG_BARCODE, result.barcode);
            NavController nav = NavHostFragment.findNavController(this);
            if (result.known) {
                nav.navigate(R.id.action_scanner_to_addEntry, args);
            } else {
                args.putBoolean(ProductFormFragment.ARG_EDIT, false);
                nav.navigate(R.id.action_scanner_to_productForm, args);
            }
        });

        binding.confirmButton.setOnClickListener(v -> onManualConfirm());
        binding.manualInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                onManualConfirm();
                return true;
            }
            return false;
        });

        boolean granted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            startCamera();
        } else if (savedInstanceState == null) {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        } else {
            showCameraDenied();
        }
    }

    private boolean returnsBarcode() {
        Bundle args = getArguments();
        return args != null && args.getBoolean(ARG_RETURN_BARCODE, false);
    }

    private void onManualConfirm() {
        binding.manualLayout.setError(null);
        String code = Ui.text(binding.manualInput);
        if (!BarcodeValidator.isValid(code)) {
            // Neveljavna koda: izpiše napako in izdelka ne išče.
            binding.manualLayout.setError(getString(R.string.err_barcode_invalid));
            return;
        }
        handled = true;
        handleBarcode(code);
    }

    private void onScanned(String code) {
        if (handled || binding == null) {
            return;
        }
        handled = true;
        handleBarcode(code);
    }

    private void handleBarcode(String code) {
        if (returnsBarcode()) {
            NavController nav = NavHostFragment.findNavController(this);
            NavBackStackEntry previous = nav.getPreviousBackStackEntry();
            if (previous != null) {
                previous.getSavedStateHandle().set(RESULT_BARCODE, code);
            }
            nav.popBackStack();
        } else {
            viewModel.lookup(code);
        }
    }

    private void startCamera() {
        binding.cameraContainer.setVisibility(View.VISIBLE);
        binding.scannerHint.setVisibility(View.VISIBLE);
        binding.cameraDeniedText.setVisibility(View.GONE);
        if (cameraExecutor == null) {
            cameraExecutor = Executors.newSingleThreadExecutor();
        }
        if (analyzer == null) {
            analyzer = new BarcodeAnalyzer(this::onScanned);
        }
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(requireContext());
        future.addListener(() -> {
            if (binding == null) {
                return;
            }
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());
                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analysis.setAnalyzer(cameraExecutor, analyzer);
                provider.unbindAll();
                provider.bindToLifecycle(getViewLifecycleOwner(), CameraSelector.DEFAULT_BACK_CAMERA,
                        preview, analysis);
            } catch (ExecutionException | IllegalArgumentException | IllegalStateException e) {
                showCameraDenied();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                showCameraDenied();
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    /** Brez kamere ostane samo polje za ročni vnos in sporočilo »Za skeniranje potrebujemo kamero«. */
    private void showCameraDenied() {
        if (binding == null) {
            return;
        }
        binding.cameraContainer.setVisibility(View.GONE);
        binding.scannerHint.setVisibility(View.GONE);
        binding.cameraDeniedText.setVisibility(View.VISIBLE);
        Snackbar.make(binding.getRoot(), R.string.camera_needed, Snackbar.LENGTH_LONG).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (analyzer != null) {
            analyzer.close();
            analyzer = null;
        }
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
            cameraExecutor = null;
        }
        binding = null;
    }
}
