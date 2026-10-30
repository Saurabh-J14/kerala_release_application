package com.techlabs.apdcl.view.sxst.device;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.Args;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.databinding.FragmentSectionSxstBinding;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class SectionSXSTFragment extends Fragment {

    private final String[] typeList = {"Cable", "OverheadLine", "OverheadLineUnbalanced"};
    private final String[] statusList = {"Connected", "Disconnected"};
    private FragmentSectionSxstBinding binding;
    private PrefManager prefManager;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSectionSxstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(getActivity());

        ArrayAdapter<String> typeAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, typeList);
        binding.typeSpinnerBar.setAdapter(typeAdapters);
        String savedTypeVal = Args.getSectionTypeSelection().getValue();
        String savedType = "Cable";
        if (savedTypeVal != null && !savedTypeVal.isEmpty()) {
            if (savedTypeVal.equals("1") || savedTypeVal.equalsIgnoreCase("Cable")) {
                savedType = "Cable";
            } else if (savedTypeVal.equals("2") || savedTypeVal.equalsIgnoreCase("OverheadLine")) {
                savedType = "OverheadLine";
            } else if (savedTypeVal.equals("23") || savedTypeVal.equalsIgnoreCase("OverheadLineUnbalanced")) {
                savedType = "OverheadLineUnbalanced";
            }
        }
        for (int i = 0; i < typeList.length; i++) {
            if (typeList[i].equalsIgnoreCase(savedType)) {
                binding.typeSpinnerBar.setSelection(i);
                break;
            }
        }

        ArrayAdapter<String> statusAdapters = new ArrayAdapter<>(requireActivity(), R.layout.custom_spinner, statusList);
        binding.statusSpinnersBar.setAdapter(statusAdapters);

        Bundle args = getArguments();
        if (args != null) {
            ArrayList<GeoPoint> geoPoints = args.getParcelableArrayList("Coordinates");
            assert geoPoints != null;
            ResponseDataUtils.calculateTotalDistance(geoPoints);
            binding.lengthTv.setText(ResponseDataUtils.calculateTotalDistance(geoPoints) + "  M");
        }

        if (args != null && args.getString("voltage") != null) {
            getEquipment(savedType, args.getString("voltage"));
        }

        binding.typeSpinnerBar.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Args.setSectionTypeSelection(binding.typeSpinnerBar.getSelectedItem().toString());
                if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireActivity())) {
                    assert args != null;
                    if (args.getString("voltage") != null) {
                        getEquipment(binding.typeSpinnerBar.getSelectedItem().toString(), args.getString("voltage"));
                    }

                } else {
                    Snackbar.make(binding.getRoot(), "No Internet Connection", Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        Args.getIsSectionValidate().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean aBoolean) {
                if (aBoolean) {
                    checkData();
                }
            }
        });

        binding.equipIdSpinnerBar.setThreshold(0);
        binding.equipIdSpinnerBar.setOnTouchListener((v, event) -> {
            if (binding.equipIdSpinnerBar.getAdapter() != null) {
                binding.equipIdSpinnerBar.showDropDown();
            }
            return false;
        });

        binding.deviceNumbersEdt.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                Args.deviceNumberChanged.setValue(s.toString());
            }
        });
        Args.deviceNumberChanged.setValue(binding.deviceNumbersEdt.getText().toString());

    }

    @Override
    public void onResume() {
        super.onResume();
        requireView().requestLayout();
    }

    @SuppressLint("SetTextI18n")
    private void getEquipment(String eqType, String voltage) {
        binding.shimmerLayout.startShimmer();
        binding.shimmerLayout.setVisibility(View.VISIBLE);
        binding.cableInfoLayout.setVisibility(View.GONE);
        if (eqType.equals("Cable")) {
            binding.deviceNumbersEdt.setText("CA_");
            binding.eqIdTv.setText("Cable ID");
        } else if (eqType.equals("OverheadLine")) {
            binding.deviceNumbersEdt.setText("OH_");
            binding.eqIdTv.setText("Line ID");
        } else {
            binding.deviceNumbersEdt.setText("UH_");
            binding.eqIdTv.setText("Line ID");
        }
        Bundle bundle = this.getArguments();
        assert bundle != null;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("Type", "Voltage");
        String getVoltage = voltage != null ? voltage.replaceAll("[^0-9.]", "") : "";
        jsonObject.addProperty("Voltage", getVoltage);
        if ("OverheadLineUnbalanced".equals(eqType)) {
            jsonObject.addProperty("Subtype", "UnbalanceOverhead");
        } else {
            jsonObject.addProperty("Subtype", eqType);
        }
        jsonObject.addProperty("UserType", prefManager.getUserType());
        if (prefManager.getEditMode().equalsIgnoreCase("NSC_SXST")){
            jsonObject.addProperty("application_id", prefManager.getApplicationID());
            jsonObject.addProperty("filename", prefManager.getFileName());
        } else if (prefManager.getEditMode().equalsIgnoreCase("SXST")) {
            jsonObject.addProperty("UploadId",  prefManager.getApplicationID());
        }
        Retrofit retrofit = RetrofitClient.getClient(requireContext());
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<EquipmentModel> call = apiInterface.getSXSTEquipment(jsonObject);
        call.enqueue(new Callback<EquipmentModel>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(@NonNull Call<EquipmentModel> call, @NonNull Response<EquipmentModel> response) {
                if (!isAdded() || binding == null) return;
                if (response.code() == 200) {
                    try {
                        binding.shimmerLayout.stopShimmer();
                        binding.shimmerLayout.setVisibility(View.GONE);
                        binding.cableInfoLayout.setVisibility(View.VISIBLE);
                        EquipmentModel equipmentModel = response.body();
                        assert equipmentModel != null;
                        if (equipmentModel.getEquipmentId() != null && !equipmentModel.getEquipmentId().isEmpty()) {
                            ArrayAdapter<String> adapters = new ArrayAdapter<>(requireContext(), R.layout.custom_spinner, equipmentModel.getEquipmentId());
                            binding.equipIdSpinnerBar.setAdapter(adapters);
                            binding.equipIdSpinnerBar.setText(equipmentModel.getEquipmentId().get(0), false);
                        } else {
                            binding.equipIdSpinnerBar.setText("DEFAULT");
                        }
                    } catch (Exception e) {
                        Log.d("Exception", String.valueOf(e.getLocalizedMessage()));
                    }
                } else {
                    binding.shimmerLayout.stopShimmer();
                    binding.shimmerLayout.setVisibility(View.GONE);
                    binding.cableInfoLayout.setVisibility(View.VISIBLE);
                    @SuppressLint("InflateParams")
                    View layout = LayoutInflater.from(requireContext()).inflate(R.layout.toast_layout, null);
                    TextView Ok = layout.findViewById(R.id.okBtn);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView header = layout.findViewById(R.id.headerTv);
                    @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                    TextView description = layout.findViewById(R.id.descripTv);
                    header.setText(response.message() + " - " + response.code());
                    description.setText(requireContext().getString(R.string.error_msg));
                    Ok.setOnClickListener(v -> {
                        getEquipment(eqType, voltage);
                    });
                    Toast toast = new Toast(requireContext());
                    toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.setView(layout);
                    toast.show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<EquipmentModel> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.shimmerLayout.stopShimmer();
                binding.shimmerLayout.setVisibility(View.GONE);
                binding.cableInfoLayout.setVisibility(View.VISIBLE);
                @SuppressLint("InflateParams")
                View layout = LayoutInflater.from(requireContext()).inflate(R.layout.toast_layout, null);
                TextView Ok = layout.findViewById(R.id.okBtn);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView header = layout.findViewById(R.id.headerTv);
                @SuppressLint({"MissingInflatedId", "LocalSuppress"})
                TextView description = layout.findViewById(R.id.descripTv);
                header.setText(requireContext().getString(R.string.error));
                description.setText(requireContext().getString(R.string.error_msg));
                Ok.setOnClickListener(v -> {
                    getEquipment(eqType, voltage);
                });
                Toast toast = new Toast(requireContext());
                toast.setGravity(Gravity.FILL_HORIZONTAL | Gravity.BOTTOM, 0, 0);
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(layout);
                toast.show();
            }
        });
    }

    private void checkData() {
        binding.deviceNumbersEdt.setError(null);
        boolean isCancel = false;
        View focusView = null;

        if (TextUtils.isEmpty(binding.deviceNumbersEdt.getText().toString().trim())) {
            binding.deviceNumbersEdt.setError(Html.fromHtml("<font color='red'>Please Enter Device Number</font>"));
            focusView = binding.deviceNumbersEdt;
            isCancel = true;
        }

        if (isCancel) {
            focusView.requestFocus();
        } else {
            if (binding.typeSpinnerBar.getSelectedItem() != null && binding.deviceNumbersEdt.getText() != null && binding.equipIdSpinnerBar.getText() != null) {
                Bundle bundle = new Bundle();
                if (binding.typeSpinnerBar.getSelectedItem().toString().equals("Cable")) {
                    bundle.putString("DeviceType", "Cable");
                } else if (binding.typeSpinnerBar.getSelectedItem().toString().equals("OverheadLine")) {
                    bundle.putString("DeviceType", "OverheadLine");
                } else {
                    bundle.putString("DeviceType", "OverheadLineUnbalanced");
                }

                if (binding.statusSpinnersBar.getSelectedItem().equals("Connected")) {
                    bundle.putString("Status", "0");
                } else {
                    bundle.putString("Status", "1");
                }

                bundle.putString("DeviceNumber", binding.deviceNumbersEdt.getText().toString().trim());

                bundle.putString("CableID", binding.equipIdSpinnerBar.getText().toString());
                Args.setSectionParameter(bundle);
            }
        }
    }

}
