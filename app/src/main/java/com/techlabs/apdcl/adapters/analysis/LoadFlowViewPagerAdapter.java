package com.techlabs.apdcl.adapters.analysis;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.techlabs.apdcl.view.fragment.ControlsFragment;
import com.techlabs.apdcl.view.fragment.LoadingLimitsFragment;
import com.techlabs.apdcl.view.fragment.VoltageLimitsFragment;
import com.techlabs.apdcl.view.fragment.NetworksFragment;
import com.techlabs.apdcl.view.fragment.ParametersFragment;

import java.util.ArrayList;
import java.util.List;

public class LoadFlowViewPagerAdapter extends FragmentStateAdapter {

    private Context context;
    private List<String> list = new ArrayList<>();
    private ParametersFragment parametersFragment;
    private NetworksFragment networksFragment;
    private ControlsFragment controlsFragment;
    private LoadingLimitsFragment loadingLimitsFragment;
    private VoltageLimitsFragment voltageLimitsFragment;

    public LoadFlowViewPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle, Context context, List<String> list) {
        super(fragmentManager, lifecycle);
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        switch (position) {
            case 0:
                parametersFragment = new ParametersFragment();
                Bundle bundle0 = new Bundle();
                bundle0.putStringArrayList("Network", (ArrayList<String>) list);
                parametersFragment.setArguments(bundle0);
                return parametersFragment;
            case 1:
                networksFragment = new NetworksFragment();
                Bundle bundle1 = new Bundle();
                bundle1.putStringArrayList("Network", (ArrayList<String>) list);
                networksFragment.setArguments(bundle1);
                return networksFragment;
            case 2:
                controlsFragment = new ControlsFragment();
                Bundle bundle2 = new Bundle();
                bundle2.putStringArrayList("Network", (ArrayList<String>) list);
                controlsFragment.setArguments(bundle2);
                return controlsFragment;
            case 3:
                loadingLimitsFragment = new LoadingLimitsFragment();
                Bundle bundle3 = new Bundle();
                bundle3.putStringArrayList("Network", (ArrayList<String>) list);
                loadingLimitsFragment.setArguments(bundle3);
                return loadingLimitsFragment;
            case 4:
                voltageLimitsFragment = new VoltageLimitsFragment();
                Bundle bundle4 = new Bundle();
                bundle4.putStringArrayList("Network", (ArrayList<String>) list);
                voltageLimitsFragment.setArguments(bundle4);
                return voltageLimitsFragment;
            default:
                return null;
        }

    }

    @Override
    public int getItemCount() {
        return 5;
    }

    public NetworksFragment getNetworksFragment() {
        return networksFragment;
    }
    public ParametersFragment getParametersFragment() {
        return parametersFragment;
    }
    public LoadingLimitsFragment getLoadingLimitsFragment() {
        return loadingLimitsFragment;
    }
    public VoltageLimitsFragment getVoltageLimitsFragment() {
        return voltageLimitsFragment;
    }
    public ControlsFragment getControlsFragment() {
        return controlsFragment;
    }
}
