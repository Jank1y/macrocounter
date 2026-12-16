package si.fri.macrocounter;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import si.fri.macrocounter.data.AppError;
import si.fri.macrocounter.data.Callback;
import si.fri.macrocounter.data.UserRepository;
import si.fri.macrocounter.databinding.ActivityMainBinding;
import si.fri.macrocounter.domain.Role;
import si.fri.macrocounter.ui.common.Message;
import si.fri.macrocounter.ui.common.Ui;
import si.fri.macrocounter.util.NetworkMonitor;

/**
 * Edina Activity. Gosti NavHostFragment in glede na vlogo iz {@code users/{uid}.vloga}
 * nastavi graf {@code nav_user} ali {@code nav_merchant}; pred prijavo pa {@code nav_auth}.
 */
public class MainActivity extends AppCompatActivity implements RoleNavigator {

    private static final String STATE_GRAPH = "graph";

    private static final Set<Integer> TOP_LEVEL_DESTINATIONS = new HashSet<>(Arrays.asList(
            R.id.loginFragment,
            R.id.homeFragment, R.id.historyFragment, R.id.shoppingListFragment, R.id.myOrdersFragment, R.id.profileFragment,
            R.id.offerFragment, R.id.merchantOrdersFragment, R.id.merchantProfileFragment));

    private ActivityMainBinding binding;
    private NavController navController;
    private UserRepository userRepository;
    private int currentGraph = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        userRepository = new UserRepository();

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = host.getNavController();

        binding.toolbar.setNavigationOnClickListener(v -> navController.navigateUp());
        binding.toolbar.setNavigationContentDescription(R.string.cd_navigate_up);
        navController.addOnDestinationChangedListener(
                (controller, destination, arguments) -> onDestinationChanged(destination));
        binding.bottomNav.setOnItemSelectedListener(
                item -> NavigationUI.onNavDestinationSelected(item, navController));

        NetworkMonitor.get(this).online().observe(this, online ->
                binding.offlineBanner.setVisibility(Boolean.TRUE.equals(online) ? View.GONE : View.VISIBLE));

        int savedGraph = savedInstanceState == null ? 0 : savedInstanceState.getInt(STATE_GRAPH, 0);
        boolean signedIn = userRepository.isSignedIn();
        if (savedGraph == R.navigation.nav_auth && !signedIn) {
            applyGraph(R.navigation.nav_auth);
        } else if (savedGraph != 0 && savedGraph != R.navigation.nav_auth && signedIn) {
            applyGraph(savedGraph);
        } else if (signedIn) {
            loadRoleAndOpen();
        } else {
            applyGraph(R.navigation.nav_auth);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_GRAPH, currentGraph);
    }

    @Override
    protected void onTitleChanged(CharSequence title, int color) {
        super.onTitleChanged(title, color);
        if (binding != null) {
            binding.toolbar.setTitle(title);
        }
    }

    @Override
    public void openRoleHome(String roleCode, boolean openProfile) {
        Role role = Role.fromCode(roleCode);
        if (role == Role.TRGOVEC) {
            applyGraph(R.navigation.nav_merchant);
        } else {
            applyGraph(R.navigation.nav_user);
            if (openProfile) {
                binding.bottomNav.setSelectedItemId(R.id.profileFragment);
            }
        }
    }

    @Override
    public void signOut() {
        userRepository.signOut();
        applyGraph(R.navigation.nav_auth);
    }

    private void loadRoleAndOpen() {
        binding.progress.setVisibility(View.VISIBLE);
        userRepository.loadRole(new Callback<String>() {
            @Override
            public void onSuccess(String role) {
                binding.progress.setVisibility(View.GONE);
                openRoleHome(role, false);
            }

            @Override
            public void onError(AppError error) {
                binding.progress.setVisibility(View.GONE);
                userRepository.signOut();
                applyGraph(R.navigation.nav_auth);
                Ui.snackbar(binding.getRoot(), Message.of(error));
            }
        });
    }

    private void applyGraph(int graphId) {
        currentGraph = graphId;
        Menu menu = binding.bottomNav.getMenu();
        menu.clear();
        if (graphId == R.navigation.nav_user) {
            binding.bottomNav.inflateMenu(R.menu.menu_user);
            binding.bottomNav.setVisibility(View.VISIBLE);
        } else if (graphId == R.navigation.nav_merchant) {
            binding.bottomNav.inflateMenu(R.menu.menu_merchant);
            binding.bottomNav.setVisibility(View.VISIBLE);
        } else {
            binding.bottomNav.setVisibility(View.GONE);
        }
        navController.setGraph(graphId);
        NavDestination current = navController.getCurrentDestination();
        if (current != null) {
            onDestinationChanged(current);
        }
    }

    private void onDestinationChanged(NavDestination destination) {
        binding.toolbar.setTitle(destination.getLabel());
        boolean topLevel = TOP_LEVEL_DESTINATIONS.contains(destination.getId());
        if (topLevel) {
            binding.toolbar.setNavigationIcon(null);
        } else {
            binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        }
        MenuItem item = binding.bottomNav.getMenu().findItem(destination.getId());
        if (item != null) {
            item.setChecked(true);
        }
    }
}
