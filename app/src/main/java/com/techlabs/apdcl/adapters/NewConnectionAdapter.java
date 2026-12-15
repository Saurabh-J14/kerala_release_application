package com.techlabs.apdcl.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.databinding.NewConnetionItemLayoutBinding;
import com.techlabs.apdcl.models.nsc.NewConnectionModel;
import com.techlabs.apdcl.view.activity.MapActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NewConnectionAdapter extends RecyclerView.Adapter<NewConnectionAdapter.ViewHolder> {

    private Context mainContext;
    private List<NewConnectionModel.Output> list;
    private List<NewConnectionModel.Output> updateList;
    private PrefManager prefManager;

    public NewConnectionAdapter(Context mainContext, List<NewConnectionModel.Output> list) {
        this.mainContext = mainContext;
        this.list = new ArrayList<>(list);
        this.updateList = new ArrayList<>(list);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        NewConnetionItemLayoutBinding binding = NewConnetionItemLayoutBinding.inflate(layoutInflater, parent, false);
        prefManager = new PrefManager(mainContext);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NewConnectionModel.Output item = list.get(position);
        holder.bindView(item);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void filter(String text) {
        list.clear();
        if (text == null || text.trim().isEmpty()) {
            list.addAll(updateList);
        } else {
            String query = text.trim().toLowerCase(Locale.US);
            for (NewConnectionModel.Output item : updateList) {
                String applicationId = item.getApplicationID();
                if (applicationId != null && applicationId.toLowerCase(Locale.US).contains(query)) {
                    list.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private NewConnetionItemLayoutBinding binding;

        public ViewHolder(@NonNull NewConnetionItemLayoutBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        @SuppressLint("SetTextI18n")
        public void bindView(NewConnectionModel.Output item) {

            try {

                if (item.getFeederid() != null && !item.getFeederid().isEmpty()) {
                    binding.newConnectionTitleLayout.feederIdTv.setText(item.getFeederid());
                } else {
                    binding.newConnectionTitleLayout.feederIdTv.setText("");
                }

                if (item.getNearestConsumerNumber() != null && !item.getNearestConsumerNumber().isEmpty()) {
                    binding.newConnectionTitleLayout.nearstConsumerNoTv.setText(item.getNearestConsumerNumber());
                } else {
                    binding.newConnectionTitleLayout.nearstConsumerNoTv.setText("");
                }

                if (item.getApplicationID() != null && !item.getApplicationID().isEmpty()) {
                    binding.newConnectionTitleLayout.applicationID.setText(item.getApplicationID());
                } else {
                    binding.newConnectionTitleLayout.applicationID.setText("");
                }

                if (item.getBeforePercentageVR() != null && !item.getBeforePercentageVR().isEmpty()) {
                    binding.newConnectionTitleLayout.beforeVr.setText(item.getBeforePercentageVR());
                } else {
                    binding.newConnectionTitleLayout.beforeVr.setText("");
                }

                if (item.getAfterPercentageVR() != null && !item.getAfterPercentageVR().isEmpty()) {
                    binding.newConnectionTitleLayout.afterVr.setText(item.getAfterPercentageVR());
                } else {
                    binding.newConnectionTitleLayout.afterVr.setText("");
                }

                if (item.getBeforeDTLoading() != null && !item.getBeforeDTLoading().isEmpty()) {
                    binding.newConnectionTitleLayout.beforeDtLoading.setText(item.getBeforeDTLoading());
                } else {
                    binding.newConnectionTitleLayout.beforeDtLoading.setText("");
                }

                if (item.getAfterDTLoading() != null && !item.getAfterDTLoading().isEmpty()) {
                    binding.newConnectionTitleLayout.afterDtLoading.setText(item.getAfterDTLoading());
                } else {
                    binding.newConnectionTitleLayout.afterDtLoading.setText("");
                }

                if (item.getRecomndPhase() != null && !item.getRecomndPhase().isEmpty()) {
                    if (item.getRecomndPhase().equals("7")) {
                        binding.newConnectionTitleLayout.recomndPhase.setText("ABC");
                    } else if (item.getRecomndPhase().equals("3")) {
                        binding.newConnectionTitleLayout.recomndPhase.setText("C");
                    } else if (item.getRecomndPhase().equals("2")) { // phase B was shown blank
                        binding.newConnectionTitleLayout.recomndPhase.setText("B");
                    } else if (item.getRecomndPhase().equals("1")) {
                        binding.newConnectionTitleLayout.recomndPhase.setText("A");
                    } else {
                        binding.newConnectionTitleLayout.recomndPhase.setText("");
                    }
                } else {
                    binding.newConnectionTitleLayout.recomndPhase.setText("");
                }

                if (item.getRemark() != null && !item.getRemark().isEmpty()) {
                    binding.newConnectionTitleLayout.remark.setText(item.getRemark());
                } else {
                    binding.newConnectionTitleLayout.remark.setText("");
                }

                if (item.getFeederid() != null && !item.getFeederid().isEmpty()) {
                    binding.newConnectionContentLayout.feederIdTv.setText(item.getFeederid());
                } else {
                    binding.newConnectionContentLayout.feederIdTv.setText("");
                }

                if (item.getNearestConsumerNumber() != null && !item.getNearestConsumerNumber().isEmpty()) {
                    binding.newConnectionContentLayout.nearstConsumerNoTv.setText(item.getNearestConsumerNumber());
                } else {
                    binding.newConnectionContentLayout.nearstConsumerNoTv.setText("");
                }

                if (item.getApplicationID() != null && !item.getApplicationID().isEmpty()) {
                    binding.newConnectionContentLayout.applicationID.setText(item.getApplicationID());
                } else {
                    binding.newConnectionContentLayout.applicationID.setText("");
                }

                if (item.getBeforePercentageVR() != null && !item.getBeforePercentageVR().isEmpty()) {
                    binding.newConnectionContentLayout.beforeVr.setText(item.getBeforePercentageVR());
                } else {
                    binding.newConnectionContentLayout.beforeVr.setText("");
                }

                if (item.getAfterPercentageVR() != null && !item.getAfterPercentageVR().isEmpty()) {
                    binding.newConnectionContentLayout.afterVr.setText(item.getAfterPercentageVR());
                } else {
                    binding.newConnectionContentLayout.afterVr.setText("");
                }

                if (item.getBeforeDTLoading() != null && !item.getBeforeDTLoading().isEmpty()) {
                    binding.newConnectionContentLayout.beforeDtLoading.setText(item.getBeforeDTLoading());
                } else {
                    binding.newConnectionContentLayout.beforeDtLoading.setText("");
                }

                if (item.getAfterDTLoading() != null && !item.getAfterDTLoading().isEmpty()) {
                    binding.newConnectionContentLayout.afterDtLoading.setText(item.getAfterDTLoading());
                } else {
                    binding.newConnectionContentLayout.afterDtLoading.setText("");
                }

                if (item.getRecomndPhase() != null && !item.getRecomndPhase().isEmpty()) {
                    if (item.getRecomndPhase().equals("7")) {
                        binding.newConnectionContentLayout.recomndPhase.setText("ABC");
                    } else if (item.getRecomndPhase().equals("3")) {
                        binding.newConnectionContentLayout.recomndPhase.setText("C");
                    } else if (item.getRecomndPhase().equals("2")) { // phase B was shown blank
                        binding.newConnectionContentLayout.recomndPhase.setText("B");
                    } else if (item.getRecomndPhase().equals("1")) {
                        binding.newConnectionContentLayout.recomndPhase.setText("A");
                    } else {
                        binding.newConnectionContentLayout.recomndPhase.setText("");
                    }
                } else {
                    binding.newConnectionContentLayout.recomndPhase.setText("");
                }

                if (item.getRemark() != null && !item.getRemark().isEmpty()) {
                    binding.newConnectionContentLayout.remark.setText(item.getRemark());
                } else {
                    binding.newConnectionContentLayout.remark.setText("");
                }

                if (item.getStatus() != null && !item.getStatus().isEmpty()) {
                    binding.newConnectionContentLayout.status.setText(item.getStatus());
                } else {
                    binding.newConnectionContentLayout.status.setText("");
                }
                if (item.getBpno() != null && !item.getBpno().isEmpty()) {
                    binding.newConnectionContentLayout.bpNo.setText(item.getBpno());
                } else {
                    binding.newConnectionContentLayout.bpNo.setText("");
                }
                if (item.getDate() != null && !item.getDate().isEmpty()) {
                    binding.newConnectionContentLayout.date.setText(item.getDate());
                } else {
                    binding.newConnectionContentLayout.date.setText("");
                }
                if (item.getOperationType() != null && !item.getOperationType().isEmpty()) {
                    binding.newConnectionContentLayout.operationType.setText(item.getOperationType());
                } else {
                    binding.newConnectionContentLayout.operationType.setText("");
                }

                if (item.getDtgisid() != null && !item.getDtgisid().isEmpty()) {
                    binding.newConnectionContentLayout.dtSwtiched.setText(item.getDtgisid());
                } else {
                    binding.newConnectionContentLayout.dtSwtiched.setText("");
                }

                if (item.getPoleNo() != null && !item.getPoleNo().isEmpty()) {
                    binding.newConnectionContentLayout.poleNo.setText(item.getPoleNo());
                } else {
                    binding.newConnectionContentLayout.poleNo.setText("");
                }

                if (item.getContractDemand() != null && !item.getContractDemand().isEmpty()) {
                    binding.newConnectionContentLayout.contractDem.setText(item.getContractDemand());
                } else {
                    binding.newConnectionContentLayout.contractDem.setText("");
                }

                if (item.getSanctionedLoad() != null && !item.getSanctionedLoad().isEmpty()) {
                    binding.newConnectionContentLayout.sancLoad.setText(item.getSanctionedLoad());
                } else {
                    binding.newConnectionContentLayout.sancLoad.setText("");
                }

                if (item.getSanctionedPhase() != null && !item.getSanctionedPhase().isEmpty()) {
                    binding.newConnectionContentLayout.sancPhase.setText(item.getSanctionedPhase());
                } else {
                    binding.newConnectionContentLayout.sancPhase.setText("");
                }

                if (item.getSanctionedCategory() != null && !item.getSanctionedCategory().isEmpty()) {
                    binding.newConnectionContentLayout.sancCategory.setText(item.getSanctionedCategory());
                } else {
                    binding.newConnectionContentLayout.sancCategory.setText("");
                }

                if (item.getServiceCableLength() != null && !item.getServiceCableLength().isEmpty()) {
                    binding.newConnectionContentLayout.serCableLength.setText(item.getServiceCableLength());
                } else {
                    binding.newConnectionContentLayout.serCableLength.setText("");
                }

                if (item.getCircle() != null && !item.getCircle().isEmpty()) {
                    binding.newConnectionContentLayout.circle.setText(item.getCircle());
                } else {
                    binding.newConnectionContentLayout.circle.setText("");
                }

                if (item.getDivision() != null && !item.getDivision().isEmpty()) {
                    binding.newConnectionContentLayout.division.setText(item.getDivision());
                } else {
                    binding.newConnectionContentLayout.division.setText("");
                }

                if (item.getSubdivision() != null && !item.getSubdivision().isEmpty()) {
                    binding.newConnectionContentLayout.subDivision.setText(item.getSubdivision());
                } else {
                    binding.newConnectionContentLayout.subDivision.setText("");
                }

                if (item.getSection() != null && !item.getSection().isEmpty()) {
                    binding.newConnectionContentLayout.section.setText(item.getSection());
                } else {
                    binding.newConnectionContentLayout.section.setText("");
                }

                if (item.getSubstationID() != null && !item.getSubstationID().isEmpty()) {
                    binding.newConnectionContentLayout.subStnID.setText(item.getSubstationID());
                } else {
                    binding.newConnectionContentLayout.subStnID.setText("");
                }

                if (item.getSubstationName() != null && !item.getSubstationName().isEmpty()) {
                    binding.newConnectionContentLayout.subStnName.setText(item.getSubstationName());
                } else {
                    binding.newConnectionContentLayout.subStnName.setText("");
                }

                if (item.getFeasibility() != null && !item.getFeasibility().isEmpty()) {
                    if (item.getFeasibility().equals("YES")) {
                        binding.newConnectionContentLayout.feasibilityImg.setImageDrawable(ContextCompat.getDrawable(mainContext, R.drawable.ic_check_circle));
                        ;
                    } else {
                        binding.newConnectionContentLayout.feasibilityImg.setImageDrawable(ContextCompat.getDrawable(mainContext, R.drawable.ic_circular_uncheck));
                    }
                } else {
                    binding.newConnectionContentLayout.feasibilityImg.setImageDrawable(ContextCompat.getDrawable(mainContext, R.drawable.ic_circular_uncheck));

                }

                View.OnClickListener onClickListener = v -> openMapActivity(item);
                binding.newConnectionTitleLayout.selectTitleBtn.setOnClickListener(onClickListener);
                binding.newConnectionContentLayout.selectBtn.setOnClickListener(onClickListener);

                binding.foldingCell.setOnClickListener(view -> {
                    binding.foldingCell.initialize(100, Color.BLUE, 3);
                    binding.foldingCell.initialize(30, 100, Color.BLUE, 3);
                    binding.foldingCell.toggle(false);
                });

            } catch (Exception e) {
                Log.d("Exception: ", String.valueOf(e.getLocalizedMessage()));
            }

        }

        private void openMapActivity(NewConnectionModel.Output item) {
            Intent intent = new Intent(mainContext, MapActivity.class);
            if (prefManager.getDatabaseSurvey() != null && !prefManager.getDatabaseSurvey().isEmpty()) {
                prefManager.setDBName(prefManager.getDatabaseSurvey());
            }
            ArrayList<String> list1 = new ArrayList<>();
            list1.add(item.getFeederid());
            intent.putStringArrayListExtra("NetworkId", list1);
            intent.putExtra("NearstConsumerNo", item.getNearestConsumerNumber());
            intent.putExtra("DeviceType", "20");
            intent.putExtra("ApplicationID", item.getApplicationID());
            intent.putExtra("ConnectedCapacity", item.getSanctionedLoad());
            intent.putExtra("phase", item.getRecomndPhase());
            intent.putExtra("CableLength", item.getServiceCableLength());
            intent.putExtra("Type", "NSC");
            prefManager.setEditMode("NSC");
            mainContext.startActivity(intent);
        }
    }

}
