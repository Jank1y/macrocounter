package si.fri.macrocounter.ui.scanner;

import android.media.Image;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import si.fri.macrocounter.domain.BarcodeValidator;

/**
 * Analiza okvirjev CameraX z ML Kit (razdelek 7.3): formati EAN-13, EAN-8, UPC-A in UPC-E.
 * Neberljiv okvir se preskoči in analizira se naslednji.
 */
public class BarcodeAnalyzer implements ImageAnalysis.Analyzer {

    /** Klic ob prvi veljavni črtni kodi; pride na glavni nit. */
    public interface Listener {
        void onBarcode(String barcode);
    }

    private final BarcodeScanner scanner;
    private final Listener listener;

    public BarcodeAnalyzer(Listener listener) {
        this.listener = listener;
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
                .build();
        this.scanner = BarcodeScanning.getClient(options);
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    @Override
    public void analyze(@NonNull ImageProxy imageProxy) {
        Image mediaImage = imageProxy.getImage();
        if (mediaImage == null) {
            imageProxy.close();
            return;
        }
        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());
        scanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    for (Barcode barcode : barcodes) {
                        String raw = barcode.getRawValue();
                        if (BarcodeValidator.isValid(raw)) {
                            listener.onBarcode(raw);
                            return;
                        }
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    public void close() {
        scanner.close();
    }
}
