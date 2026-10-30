package com.techlabs.apdcl.view.fragment;


import com.techlabs.apdcl.Utils.ResponseDataUtils;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.LoadFlowArgument;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.FragmentControlsBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class ControlsFragment extends Fragment {

    private FragmentControlsBinding binding;
    private final String[] TransformerTabOperation = {"Normal Tap Operation", "Infinite Taps", "Lock Taps at their specified positions", "Disable Tap Changer"};
    private final String[] RegulatorTabOperation = {"Normal Tap Operation", "Normal Tap Operation - Lowest Tap In Range",
            "Normal Tap Operation - Highest Tap In Range", "Infinite Taps",
            "Lock Taps At Their Specified Positions", "Disable Tap Changer"};
    private LoadFlowArgument mListener;
    private PrefManager prefManager;

    public ControlsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            mListener = (LoadFlowArgument) getActivity();
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity() + " must implement BottomSheetListener");
        }
        binding = FragmentControlsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefManager = new PrefManager(getActivity());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, TransformerTabOperation);
        binding.transformerTabOperation.setAdapter(adapter);
        ArrayAdapter<String> adapter1 = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, RegulatorTabOperation);
        binding.regularTabOperation.setAdapter(adapter1);

       /* binding.okBtn.setOnClickListener(view1 -> {
            Bundle bundle = this.getArguments();
            sendJsonObjectToActivity();

        });

        binding.cancelBtn.setOnClickListener(view1 -> {
            JsonObject jsonObject = new JsonObject();
            JsonObject dashBoardJsonObject = new JsonObject();
            List<String> list = new ArrayList<>();
            jsonObject.addProperty("isLoadFlow", false);
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, list);
            }
        });*/

    }

    public void sendJsonObjectToActivity() {
        JsonObject jsonObject = new JsonObject();
        JsonObject dashBoardJsonObject = new JsonObject();
        Bundle bundle = this.getArguments();
        if (bundle != null && bundle.get("Network") != null) {
            List<String> list = new ArrayList<String>((ArrayList<String>) Objects.requireNonNull(bundle.get("Network")));
            JsonArray jsonArray = new Gson().toJsonTree(list).getAsJsonArray();
            jsonObject.add("NetworkId", jsonArray);
            dashBoardJsonObject.add("NetworkId", jsonArray);
            dashBoardJsonObject.addProperty("UserType", prefManager.getUserType());
            jsonObject.addProperty("Username", prefManager.getUserName());

            String cymdbnet = prefManager.getDBName();
            if (cymdbnet != null && !cymdbnet.isEmpty() && !"null".equalsIgnoreCase(cymdbnet)) {
                jsonObject.addProperty("CYMDBNET", cymdbnet);
            } else {
                jsonObject.add("CYMDBNET", com.google.gson.JsonNull.INSTANCE);
            }

            android.content.Intent intent = getActivity().getIntent();
            boolean isSXST = intent != null && "SXST".equals(intent.getStringExtra("Type"));
            if (isSXST) {
                jsonObject.addProperty("Loadflowtype", "SXST");
                String idVal = intent.getStringExtra("id");
                if (idVal == null) idVal = intent.getStringExtra("ID");
                try {
                    assert idVal != null;
                    jsonObject.addProperty("id", Integer.parseInt(idVal));
                } catch (Exception e) {
                    jsonObject.addProperty("id", idVal);
                }
            } else {
                jsonObject.addProperty("Loadflowtype", "Database");
            }
            jsonObject.addProperty("method", "NewtonRaphsonUnbalanced");
            jsonObject.addProperty("Tolerance", "0.1");
            jsonObject.addProperty("Iterations", "60");
            jsonObject.addProperty("AmbientTemperature", "25");
            jsonObject.addProperty("hour", "11");
            jsonObject.addProperty("minute", "56");
            jsonObject.addProperty("TransformerTapOperationMode", "Normal");
            jsonObject.addProperty("EquipmentRatings", "0");
            jsonObject.addProperty("ProtectiveDeviceRatings", "0");
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, list);
            }
        } else {
            ResponseDataUtils.showSnackbar(binding != null ? binding.getRoot() : null, getActivity(), "Please Select Network");
        }
    }


    public boolean hasValidData() {
        if (binding == null || binding.transformerTabOperation == null || binding.regularTabOperation == null) {
            return false;
        }
        String transformerSelection = binding.transformerTabOperation.getSelectedItem().toString();
        String regulatorSelection = binding.regularTabOperation.getSelectedItem().toString();
        return !transformerSelection.isEmpty() && !regulatorSelection.isEmpty();
    }

}