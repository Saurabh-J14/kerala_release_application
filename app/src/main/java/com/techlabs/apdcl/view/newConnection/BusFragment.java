package com.techlabs.apdcl.view.newConnection;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.FragmentBusBinding;

public class BusFragment extends Fragment {

    private FragmentBusBinding binding;
    private final String[] status = {"Connected", "DisConnected"};
    private final String applicationId;
    private PrefManager prefManager;

    public BusFragment(String networkId, String applicationId, String voltage) {
        this.applicationId = applicationId;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBusBinding.inflate(inflater, container, false);
        prefManager = new PrefManager(getActivity());
        return binding.getRoot();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.deviceNumberEdt.setText("BUS_");
        binding.workTaskTv.setText(prefManager.getApplicationID());
        binding.addTaskBtn.setOnClickListener(v -> TaskDialogHelper.showTaskDialog(requireContext(), prefManager, "Bus"));

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, status);
        binding.statusSpinnerBar.setAdapter(statusAdapters);

        Args.getNSCIsBusValidate().observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean) {
                checkDetails();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        requireView().requestLayout();
    }

    private void checkDetails() {
        if (binding != null && binding.deviceNumberEdt.getText() != null && binding.widthEdt.getText() != null && binding.statusSpinnerBar.getSelectedItem() != null) {
            Bundle bundle = new Bundle();
            bundle.putString("DeviceNumber", binding.deviceNumberEdt.getText().toString());
            bundle.putString("DeviceType", "Bus");
            bundle.putString("Width", binding.widthEdt.getText().toString());
            bundle.putString("ConnectionStatus", binding.statusSpinnerBar.getSelectedItem().toString());

            Args.setNSCBusParameter(bundle);
        }
    }
}
