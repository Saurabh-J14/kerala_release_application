package com.techlabs.apdcl.view.fragment;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.PrefManager;
import com.techlabs.apdcl.Utils.ResponseDataUtils;
import com.techlabs.apdcl.Utils.custom.VoltageDonutView;
import com.techlabs.apdcl.databinding.FragmentDashboardBinding;
import com.techlabs.apdcl.models.ProjectModel;
import com.techlabs.apdcl.models.dashboard.DatabaseModel;
import com.techlabs.apdcl.retrofit.ApiInterface;
import com.techlabs.apdcl.retrofit.RetrofitClient;
import com.techlabs.apdcl.view.activity.LoginActivity;
import com.techlabs.apdcl.view.activity.Profile;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class DashboardFragment extends Fragment {

    private final List<ValueAnimator> activeAnimators = new ArrayList<>();
    private FragmentDashboardBinding binding;
    private PrefManager prefManager;
    private Call<DatabaseModel> dashboardCall;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefManager = new PrefManager(requireContext().getApplicationContext());

        binding.toolbar.setTitle("Dashboard");
        binding.toolbar.inflateMenu(R.menu.dashboard_menu);
        binding.shimmerView.startShimmer();

        MenuItem profileItem = binding.toolbar.getMenu().findItem(R.id.menu_profile);
        // SXST, Work Measurement, Network and Survey are on the bottom bar in DropDownActivity.

        if (profileItem != null) {
            profileItem.setActionView(R.layout.profile);
            View profileView = profileItem.getActionView();

            assert profileView != null;
            TextView userLetter = profileView.findViewById(R.id.userProfile);
            // String name = prefManager.getName();
            // first letter of the employee name from the selected seat, as on Profile; the saved name only when there is no seat
            String name = "";
            try {
                name = new org.json.JSONObject(prefManager.getEmployeeSeat()).optString("employee_name", "").trim();
            } catch (Exception ignored) {
            }
            if (name.isEmpty()) name = prefManager.getName();
            userLetter.setText(name != null && !name.isEmpty() ? name.substring(0, 1).toUpperCase() : "U");
            profileView.setOnClickListener(v -> {
                if (isAdded() && getContext() != null) {
//                    startActivity(new Intent(requireActivity(), Profile.class));
                }
            });

        } else {
            Log.e("DashboardFragment", "menu_profile item NOT FOUND");
        }

        // Keep the last cards above the activity's bottom bar, which overlaps this screen
        View bottomNav = requireActivity().findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.post(() -> {
                if (binding != null) {
                    binding.dashboardScroll.setPadding(binding.dashboardScroll.getPaddingLeft(), binding.dashboardScroll.getPaddingTop(),
                            binding.dashboardScroll.getPaddingRight(), bottomNav.getHeight() + (int) (16 * getResources().getDisplayMetrics().density));
                }
            });
        }

        binding.swipeRefresh.setColorSchemeResources(R.color.blue, R.color.fuse_color);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_profile) {
                if (isAdded() && getContext() != null) {
                    startActivity(new Intent(requireActivity(), Profile.class));
                }
                return true;
            }
            return false;
        });

        binding.swipeRefresh.setOnRefreshListener(() -> {
            if (isAdded() && getContext() != null) {
                getDashboardData();
            }
        });

        if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireActivity())) {
            getProject();
        } else {
            Snackbar.make(binding.getRoot(), requireContext().getString(R.string.no_internet_connection), Snackbar.LENGTH_LONG).setAction("Retry", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (ResponseDataUtils.checkInternetConnectionAndInternetAccess(requireActivity())) {
                        getProject();
                    }
                }
            }).show();
        }
    }

    private void getProject() {
        binding.dashboardLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        Retrofit retrofit = RetrofitClient.getClient(requireActivity());
        ApiInterface apiInterface = retrofit.create(ApiInterface.class);
        Call<ProjectModel> call = apiInterface.getProject();
        call.enqueue(new Callback<ProjectModel>() {
            @Override
            public void onResponse(@NonNull Call<ProjectModel> call, @NonNull Response<ProjectModel> response) {
                if (!isAdded() || binding == null || prefManager == null) return;
                if (response.code() == 200) {
                    ProjectModel projectModel = response.body();
                    if (projectModel != null) {
                        List<ProjectModel.ProjectName> projectList = projectModel.getProjectName() != null ? projectModel.getProjectName() : new ArrayList<>();
                        for (ProjectModel.ProjectName project : projectList) {
                            if ("Propose".equalsIgnoreCase(project.getServerType())) {
                                prefManager.setDatabaseSurvey(project.getDatabase());
                            } else if ("Production".equalsIgnoreCase(project.getServerType())
                                    && project.getProjectName() != null
                                    && !project.getProjectName().isEmpty()) {
                                prefManager.setProjectName(project.getProjectName());
                            }
                        }
                        getDashboardData();
                    } else {
                        // empty reply: stop the shimmer and offer Retry (it ran forever before)
                        binding.shimmerView.stopShimmer();
                        binding.shimmerView.setVisibility(View.GONE);
                        binding.dashboardLayout.setVisibility(View.VISIBLE);
                        Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_INDEFINITE)
                                .setAnchorView(requireActivity().findViewById(R.id.bottomNav))
                                .setAction("Retry", v -> getProject()).show();
                    }
                } else if (response.code() == 401) {
                    prefManager.setIsUserLogin(false);
                    Intent intent = new Intent(requireActivity(), LoginActivity.class);
                    startActivity(intent);
                    requireActivity().finish();
                } else {
                    // Show the screen again with Retry, otherwise the shimmer stays
                    binding.shimmerView.stopShimmer();
                    binding.shimmerView.setVisibility(View.GONE);
                    binding.dashboardLayout.setVisibility(View.VISIBLE);
                    Snackbar.make(binding.getRoot(), "Server error (" + response.code() + "). Please try again.", Snackbar.LENGTH_INDEFINITE)
                            .setAnchorView(requireActivity().findViewById(R.id.bottomNav))
                            .setAction("Retry", v -> getProject()).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProjectModel> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);
                binding.dashboardLayout.setVisibility(View.VISIBLE);
                Snackbar.make(binding.getRoot(), getString(R.string.error_msg), Snackbar.LENGTH_INDEFINITE)
                        .setAnchorView(requireActivity().findViewById(R.id.bottomNav))
                        .setAction("Retry", v -> getProject()).show();
            }
        });
    }

    private void getDashboardData() {
        if (!isAdded() || getContext() == null || binding == null) return;
        binding.dashboardLayout.setVisibility(View.GONE);
        binding.shimmerView.setVisibility(View.VISIBLE);
        binding.shimmerView.startShimmer();
        if (dashboardCall != null && !dashboardCall.isCanceled()) {
            dashboardCall.cancel();
        }
        ApiInterface apiInterface = RetrofitClient.getClient(requireContext()).create(ApiInterface.class);
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("NetworkId", new JsonArray());
        jsonObject.addProperty("UserType", prefManager.getUserType());
        jsonObject.addProperty("Project", prefManager.getProjectName());
        jsonObject.addProperty("Group5", "");
        jsonObject.addProperty("Group4", "");
        jsonObject.addProperty("Group3", "");
        jsonObject.addProperty("Group2", "");
        jsonObject.addProperty("Group1", "");
        jsonObject.addProperty("DashBoardType", "Main");
        jsonObject.addProperty("CYMDBNET", "");
        jsonObject.addProperty("Mode", "Mobile");
        dashboardCall = apiInterface.DatabaseList(jsonObject);
        dashboardCall.enqueue(new Callback<DatabaseModel>() {
            @Override
            public void onResponse(@NonNull Call<DatabaseModel> call, @NonNull Response<DatabaseModel> response) {
                if (!isAdded() || getContext() == null || binding == null) return;
                binding.swipeRefresh.setRefreshing(false);
                binding.dashboardLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                // if (response.code() == 200 && response.body() != null) {
                if (response.code() == 200 && response.body() != null && response.body().getOutput() != null) { // no "output" crashed the home screen
                    DatabaseModel.Output data = response.body().getOutput();

                    valueAnimator(binding.txtActualKva, data.getCustomeraLoad() != null ? data.getCustomeraLoad().getActualKVA() : 0.0, 1000);
                    valueAnimator(binding.txtConnectedKva, data.getCustomeraLoad() != null ? data.getCustomeraLoad().getConnectedKVA() : 0.0, 1000);
                    valueAnimator(binding.txtCustomer, data.getCustomerCountall() != null ? data.getCustomerCountall().getConsumerCount() : 0, 1000);
                    valueAnimator(binding.txtDtCount, data.getDTCount() != null ? data.getDTCount().getDTCount() : 0, 1000);
                    valueAnimator(binding.txtFuseCount, data.getFuseCount() != null ? data.getFuseCount().getCount() : 0, 1000);
                    valueAnimator(binding.txtBreakerCount, data.getCBCount() != null ? data.getCBCount().getCount() : 0, 1000);
                    valueAnimator(binding.txtSwitchCount, data.getSwitchCount() != null ? data.getSwitchCount().getCount() : 0, 1000);
                    valueAnimator(binding.txtPowerTransformerCount, data.getNetworkinfo() != null ? data.getNetworkinfo().getPowerTotal() : 0, 1000);

                    double cableLength = data.getCableLen() != null ? data.getCableLen().getLength() : 0.0;
                    double overheadLength = data.getOverheadlen() != null ? data.getOverheadlen().getLength() : 0.0;
                    double totalLength = cableLength + overheadLength;

                    valueAnimator(binding.txtCableLength, cableLength, 1000);
                    valueAnimator(binding.txtOverHeadLength, overheadLength, 1000);
                    valueAnimator(binding.txtTotalLength, totalLength, 1000);

//                    updatePoleChart(data.getNetworkinfo() != null ? data.getNetworkinfo().getVoltageWise() : null);

                } else if (response.code() == 401) {
                    handleLogout();
                } else {
                    Snackbar.make(binding.getRoot(), "Server error (" + response.code() + "). Please try again.", Snackbar.LENGTH_LONG).setAnchorView(requireActivity().findViewById(R.id.bottomNav)).setAction("Retry", new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            getDashboardData();
                        }
                    }).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<DatabaseModel> call, @NonNull Throwable t) {
                if (!isAdded() || getContext() == null || binding == null) return;

                if (call.isCanceled()) return;

                binding.swipeRefresh.setRefreshing(false);
                binding.dashboardLayout.setVisibility(View.VISIBLE);
                binding.shimmerView.stopShimmer();
                binding.shimmerView.setVisibility(View.GONE);

                Snackbar.make(binding.getRoot(), "Something went wrong. Try again.", Snackbar.LENGTH_LONG).setAnchorView(requireActivity().findViewById(R.id.bottomNav)).setAction("Retry", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        getDashboardData();
                    }
                }).show();

            }
        });
    }

    @SuppressLint("DefaultLocale")
    private void valueAnimator(final TextView textView, double targetValue, int duration) {
        if (textView == null || !isAdded() || binding == null) return;

        ValueAnimator animator = ValueAnimator.ofFloat(0f, (float) targetValue);
        animator.setDuration(duration);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            if (!isAdded() || binding == null) return;

            float animatedValue = (float) animation.getAnimatedValue();
            if (textView.getId() == R.id.txtCableLength ||
                    textView.getId() == R.id.txtOverHeadLength ||
                    textView.getId() == R.id.txtTotalLength) {
                textView.setText(String.format("%.2f km", animatedValue));
            } else {
                textView.setText(String.valueOf(Math.round(animatedValue)));
            }
        });
        activeAnimators.add(animator);
        animator.start();
    }

    private void updatePoleChart(List<DatabaseModel.VoltageWise> voltageWise) {
        if (!isAdded() || getContext() == null || binding == null) return;

        binding.donutContainer.removeAllViews();
        if (voltageWise == null || voltageWise.isEmpty()) return;

        DatabaseModel.VoltageWise v132_33 = null;
        DatabaseModel.VoltageWise v33 = null;
        DatabaseModel.VoltageWise v33_11 = null;
        DatabaseModel.VoltageWise v11 = null;

        for (DatabaseModel.VoltageWise item : voltageWise) {
            if (item == null || item.getGroup2() == null) continue;
            String group = item.getGroup2().trim();
            String groupNormalized = group.replace(" ", "").toUpperCase();

            if (groupNormalized.contains("132")) {
                v132_33 = item;
            } else if (groupNormalized.equals("33") || groupNormalized.equals("33KV")) {
                v33 = item;
            } else if (groupNormalized.contains("33/11")) {
                v33_11 = item;
            } else if (groupNormalized.contains("11")) {
                v11 = item;
            }
        }

        List<DatabaseModel.VoltageWise> ordered = new ArrayList<>();
        if (v132_33 != null) ordered.add(v132_33);
        if (v33 != null) ordered.add(v33);
        if (v33_11 != null) ordered.add(v33_11);
        // Only 132/33, 33 and 33/11 are shown; uncomment to show the 11 kV donut again
        // if (v11 != null) ordered.add(v11);

        // Only the voltage levels above are shown. The API also returns office/zone groups
        // (BREB, DPDC, PGCB, SND01...), which were appended here; uncomment to show them again.
        // for (DatabaseModel.VoltageWise item : voltageWise) {
        //     if (item == null || item.getGroup2() == null) continue;
        //     if (!ordered.contains(item)) {
        //         ordered.add(item);
        //     }
        // }

        for (DatabaseModel.VoltageWise item : ordered) {
            if (item == null || item.getGroup2() == null) continue;
            String group = item.getGroup2().trim();
            String groupNormalized = group.replace(" ", "").toUpperCase();

            int feeder = item.getNetworkType0Count() != null ? item.getNetworkType0Count() : 0;
            int pss = item.getNetworkType1Count() != null ? item.getNetworkType1Count() : 0;

            int feederColor = 0;
            int pssColor = 0;

            if (groupNormalized.contains("11") || groupNormalized.contains("33") || groupNormalized.contains("132")) {
                feederColor = R.color.feeder_default;
                pssColor = R.color.pss;
            }

            addDonut(group, feeder, pss,
                    feederColor == 0 ? R.color.feeder_11 : feederColor,
                    pssColor == 0 ? R.color.pss_default : pssColor);
        }
    }

    @SuppressLint("SetTextI18n")
    private void addDonut(String title, int feeder, int pss, int feederColor, int pssColor) {
        if (!isAdded() || getContext() == null || binding == null) return;

        View view = LayoutInflater.from(getContext()).inflate(R.layout.voltage_donut_item, binding.donutContainer, false);

        TextView txtVoltage = view.findViewById(R.id.txtVoltage);
        VoltageDonutView donut = view.findViewById(R.id.donut);
        LinearLayout legendContainer = view.findViewById(R.id.legendContainer);

        donut.setData(feeder, pss, feederColor, pssColor);

        int bgColorRes;
        if (title.startsWith("132/33")) {
            bgColorRes = R.color.pss_132;
        } else if (title.startsWith("33/11")) {
            bgColorRes = R.color.pss_33;
        } else if (title.startsWith("33")) {
            bgColorRes = R.color.feeder_33;
        } else {
            bgColorRes = R.color.feeder_default;
        }
        int resolvedBgColor = getResources().getColor(bgColorRes);

        String displayTitle = title;
        String normalized = displayTitle.replace(" ", "").toUpperCase();
        if (!normalized.contains("KV")) {
            displayTitle = displayTitle + " kV";
        }

        txtVoltage.setText(displayTitle);
        txtVoltage.setTypeface(null, android.graphics.Typeface.BOLD);
        txtVoltage.setTextColor(Color.BLACK);
        txtVoltage.setPadding(18, 8, 18, 8);
        txtVoltage.setBackgroundResource(R.drawable.bg_voltage_label);

        android.graphics.drawable.GradientDrawable drawable =
                (android.graphics.drawable.GradientDrawable) txtVoltage.getBackground().mutate();

        drawable.setColor(Color.argb(40,
                Color.red(resolvedBgColor),
                Color.green(resolvedBgColor),
                Color.blue(resolvedBgColor)
        ));

        drawable.setStroke((int) (getResources().getDisplayMetrics().density), Color.argb(180,
                Color.red(resolvedBgColor),
                Color.green(resolvedBgColor),
                Color.blue(resolvedBgColor)
        ));

        legendContainer.removeAllViews();

        if (feeder > 0) {
            TextView tv = new TextView(getContext());
            tv.setText("● Feeder");
            tv.setTextSize(12f);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setTextColor(getResources().getColor(feederColor));
            tv.setPadding(0, 4, 16, 4);
            legendContainer.addView(tv);
        }

        if (pss > 0) {
            TextView tv = new TextView(getContext());
            tv.setText("● PSS");
            tv.setTextSize(12f);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setTextColor(getResources().getColor(pssColor));
            tv.setPadding(0, 4, 16, 4);
            legendContainer.addView(tv);
        }

        binding.donutContainer.addView(view);
    }

    private void handleLogout() {
        if (!isAdded() || requireActivity().isFinishing()) return;

        prefManager.setIsUserLogin(false);
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dashboardCall != null && !dashboardCall.isCanceled()) {
            dashboardCall.cancel();
            dashboardCall = null;
        }

        for (ValueAnimator animator : activeAnimators) {
            if (animator != null && animator.isRunning()) {
                animator.cancel();
                animator.removeAllUpdateListeners();
            }
        }
        activeAnimators.clear();

        if (binding != null) {
            binding.shimmerView.stopShimmer();
            binding.shimmerView.setVisibility(View.GONE);
            binding.swipeRefresh.setOnRefreshListener(null);
            binding.toolbar.setOnMenuItemClickListener(null);
            binding = null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        prefManager = null;
    }
}
