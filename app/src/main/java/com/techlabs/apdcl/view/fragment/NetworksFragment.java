package com.techlabs.apdcl.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.Utils.LoadFlowArgument;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.adapters.NetworkIdAdapter;
import com.techlabs.apdcl.databinding.FragmentNetworksBinding;

import java.util.ArrayList;
import java.util.List;

public class NetworksFragment extends Fragment implements NetworkIdAdapter.OnNetworkSelectionChangedListener {

    private FragmentNetworksBinding binding;
    private LoadFlowArgument mListener;
    private PrefManager prefManager;
    private NetworkIdAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            mListener = (LoadFlowArgument) getActivity();
        } catch (ClassCastException e) {
            throw new ClassCastException(getActivity() + " must implement BottomSheetListener");
        }
        binding = FragmentNetworksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefManager = new PrefManager(getActivity());

        Bundle bundle = this.getArguments();
        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setNestedScrollingEnabled(true);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        if (bundle != null) {
            List<String> list = new ArrayList<String>((ArrayList<String>) bundle.get("Network"));
            adapter = new NetworkIdAdapter(list, this);
            binding.recyclerView.setAdapter(adapter);
        }

        /*binding.okBtn.setOnClickListener(view1 -> {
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
        updateVisible();
    }

    private void updateVisible() {
        binding.alert.setVisibility(adapter.isAnyCheckboxChecked() ? View.GONE : View.VISIBLE);
        binding.alert.requestFocus();
    }

    public void sendJsonObjectToActivity() {
        JsonObject jsonObject = new JsonObject();
        JsonObject dashBoardJsonObject = new JsonObject();
        List<String> selectedNetworks = adapter.getSelectedNetworks();

        if (!selectedNetworks.isEmpty()) {
            JsonArray jsonArray = new Gson().toJsonTree(selectedNetworks).getAsJsonArray();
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
                    jsonObject.addProperty("id", Integer.parseInt(idVal));
                } catch (Exception e) {
                    jsonObject.addProperty("id", idVal);
                }
            } else {
                jsonObject.addProperty("Loadflowtype", "Database");
            }
            jsonObject.addProperty("method", "VoltageDropUnbalanced");
            jsonObject.addProperty("Tolerance", "0.01");
            jsonObject.addProperty("Iterations", "60");
            jsonObject.addProperty("AmbientTemperature", "77");
            jsonObject.addProperty("hour", "12");
            jsonObject.addProperty("minute", "15");
            jsonObject.addProperty("TransformerTapOperationMode", "Normal");
            jsonObject.addProperty("EquipmentRatings", "0");
            jsonObject.addProperty("ProtectiveDeviceRatings", "0");
            if (mListener != null) {
                mListener.onJsonObjectReceived(jsonObject, dashBoardJsonObject, selectedNetworks);
            }
        } else {
            Snackbar snack = Snackbar.make(getActivity().findViewById(android.R.id.content), "Please Select Network!", Snackbar.LENGTH_LONG);
            snack.show();
        }
    }
    public boolean hasValidData() {
        return adapter != null && !adapter.getSelectedNetworks().isEmpty();
    }


    @Override
    public void onSelectionChanged(boolean isAnySelected) {
        updateVisible();
    }
}