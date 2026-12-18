package com.techlabs.apdcl.retrofit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.models.ConsumerModel;
import com.techlabs.apdcl.models.CreateSXSTModel;
import com.techlabs.apdcl.models.DashBoardModel;
import com.techlabs.apdcl.models.DeleteFeature;
import com.techlabs.apdcl.models.DeleteSXSTModel;
import com.techlabs.apdcl.models.DeviceIdModel;
import com.techlabs.apdcl.models.EquipmentModel;
import com.techlabs.apdcl.models.FindDeviceModel;
import com.techlabs.apdcl.models.UpdateScenarioLoadflowStatusModel;
import com.techlabs.apdcl.models.Line.Cable;
import com.techlabs.apdcl.models.Line.Overhead;
import com.techlabs.apdcl.models.Line.Unbalanced;
import com.techlabs.apdcl.models.LoadFlowEditModel;
import com.techlabs.apdcl.models.Logout;
import com.techlabs.apdcl.models.OrumanetLoginModel;
import com.techlabs.apdcl.models.PhaseStatus;
import com.techlabs.apdcl.models.ProjectModel;
import com.techlabs.apdcl.models.ReportNameModel;
import com.techlabs.apdcl.models.SXSTStausModel;
import com.techlabs.apdcl.models.ShuntReactorModel;
import com.techlabs.apdcl.models.Topology;
import com.techlabs.apdcl.models.VoltageModel;
import com.techlabs.apdcl.models.analysis.AnalysisInformationModel;
import com.techlabs.apdcl.models.analysis.FaultFlowDetailedModel;
import com.techlabs.apdcl.models.analysis.LoadAllocationModel;
import com.techlabs.apdcl.models.analysis.LoadFlowFesibilityModel;
import com.techlabs.apdcl.models.analysis.ShortCircuitAnalysisModel;
import com.techlabs.apdcl.models.analysis.ShortCircuitBoxModel;
import com.techlabs.apdcl.models.analysis.ShortCircuitDetailedModel;
import com.techlabs.apdcl.models.dashboard.DatabaseModel;
import com.techlabs.apdcl.models.dashboard.NetworkIDModel;
import com.techlabs.apdcl.models.del.DeleteModel;
import com.techlabs.apdcl.models.del.UpdateDeviceModel;
import com.techlabs.apdcl.models.device.Battery;
import com.techlabs.apdcl.models.device.Breaker;
import com.techlabs.apdcl.models.device.DashboardModel;
import com.techlabs.apdcl.models.device.Fuse;
import com.techlabs.apdcl.models.device.PhotoVoltaic;
import com.techlabs.apdcl.models.device.SXSTSourceModel;
import com.techlabs.apdcl.models.device.ShuntCapacitor;
import com.techlabs.apdcl.models.device.SpotLoad;
import com.techlabs.apdcl.models.device.Switch;
import com.techlabs.apdcl.models.device.Transformer;
import com.techlabs.apdcl.models.device.Wind;
import com.techlabs.apdcl.models.device.Bus;
import com.techlabs.apdcl.models.loadflow.LoadFlowBoxData;
import com.techlabs.apdcl.models.measurement.WorkMeasurementListModel;
import com.techlabs.apdcl.models.nsc.NewConnectionModel;
import com.techlabs.apdcl.models.report.AbnormalReport;
import com.techlabs.apdcl.models.report.DetailedReport;
import com.techlabs.apdcl.models.report.OverLoadConductorReport;
import com.techlabs.apdcl.models.report.OverLoadLineAndCablesReport;
import com.techlabs.apdcl.models.report.OverLoadTransformerReport;
import com.techlabs.apdcl.models.report.TransformerReport;
import com.techlabs.apdcl.models.sxst.CheckSldUploadedModel;
import com.techlabs.apdcl.models.sxst.SXSTListModel;
import com.techlabs.apdcl.models.sxst.FinalizeSXSTModel;
import com.techlabs.apdcl.models.sxst.GetLabourDataModel;
import com.techlabs.apdcl.models.sxst.GetTaskStructureModel;
import com.techlabs.apdcl.models.sxst.EqpModIfViewModel;
import com.techlabs.apdcl.models.sxst.SaveLabourModel;
import com.techlabs.apdcl.models.sxst.UploadedDocumentsModel;
import com.techlabs.apdcl.models.sxst.SaveStructureModel;
import com.techlabs.apdcl.models.sxst.SamagraListModel;
import com.techlabs.apdcl.models.sxst.OrumanetNetworkListModel;
import com.techlabs.apdcl.models.sxst.StructureListModel;
import com.techlabs.apdcl.models.sxst.TaskListModel;
import com.techlabs.apdcl.models.sxst.LabourMasterModel;
import com.techlabs.apdcl.models.sxst.LabourListModel;
// import com.techlabs.apdcl.models.sxst.DmsRequestNumberModel;
import com.techlabs.apdcl.models.sxst.TaskMasterModel;
import com.techlabs.apdcl.models.sxst.StructureMasterModel;
import com.techlabs.apdcl.models.trace.Tracing;
import com.techlabs.apdcl.models.zoom.ZoomToLayer;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface ApiInterface {

    @POST("AdminPanel/user/sso-landing/")
    Call<ResponseBody> ssoLanding(@Body JsonObject jsonObject);

    @GET("AdminPanel/user/exchange-code/")
    Call<JsonObject> exchangeCode(@Query("code") String code);

    // new x-na-token from the refresh token (body: refresh + access), used by RetrofitClient on 401 token_not_valid
    @POST("AdminPanel/user/api/token/refresh/")
    Call<JsonObject> refreshNaToken(@Body JsonObject jsonObject);

    @POST("AdminPanel/user/logout/")
    Call<Logout> logout(@Body JsonObject jsonObject);

    @GET("Project/")
    Call<ProjectModel> getProject();

    @POST("dashboard/")
    Call<DashBoardModel> getDashboardData(@Body JsonObject jsonObject);

    @POST("dashboard/")
    Call<DatabaseModel> DatabaseList(@Body JsonObject body);

    @POST("dashboard/")
    Call<NetworkIDModel> NetworkList(@Body JsonObject body);

    @POST
    Call<JsonObject> getNetworkData(@Url String url, @Body JsonObject requestData);

    @POST("LayermodelInfo/")
    Call<Cable> getCableData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Overhead> getOverheadData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Unbalanced> getUnbalancedData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Breaker> getBreakerData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Fuse> getFuseData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<SpotLoad> getSpotLoadData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Switch> getSwitchData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Transformer> getTransformerData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<ShuntCapacitor> getShuntCapacitorData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<DashboardModel> getSourceData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<ShuntReactorModel> getReactorData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Battery> getBatteryData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Wind> getWindData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<Bus> getBusData(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<PhotoVoltaic> getPhotoVoltaicData(@Body JsonObject jsonObject);

    @POST("networkzoomtolayer/")
    Call<ZoomToLayer> getNetworkZoomToLayer(@Body JsonObject jsonObject);

    @POST("EquipmentInfo/")
    Call<EquipmentModel> getEquipmentData(@Body JsonObject jsonObject);

    @POST("EquipmentInfo/")
    Call<ShortCircuitAnalysisModel> getShortCircuitCalData(@Body JsonObject jsonObject);
    @POST("EquipmentInfo/")
    Call<PhaseStatus> getPhaseStatus(@Body JsonObject jsonObject);

    @POST("tracenew/")
    Call<Tracing> getTracingData(@Body JsonObject jsonObject);

    @POST("SXST/tracenewsxst/")
    Call<Tracing> getSXSTTracingData(@Body JsonObject jsonObject);

    @POST("topology/")
    Call<Topology> getTopologyData(@Body JsonObject jsonObject);

    @POST("Selected_Feeder/")
    Call<ResponseBody> getSelectedFeeder(@Body JsonObject jsonObject);

    @POST("loadallocation/")
    Call<LoadAllocationModel> LoadAllocation(@Body JsonObject jsonObject);

    @POST("analysis_information/")
    Call<AnalysisInformationModel> AnalysisInformatio(@Body JsonObject jsonObject);

    @POST("LoadflowAnalysis/")
    Call<JsonObject> LoadFlow(@Body JsonObject jsonObject);

    @POST("loadflowbox/")
    Call<LoadFlowBoxData> getLoadFlowBoxData(@Body JsonObject jsonObject);

    @POST("loadflowedit/")
    Call<LoadFlowEditModel> LoadFlowEdt(@Body JsonObject jsonObject);

    @POST("report/")
    Call<TransformerReport> getTransformerReport(@Body JsonObject jsonObject);

    @POST("reportName/")
    Call<ReportNameModel> getReportName(@Body JsonObject jsonObject);

    @POST("report/")
    Call<AbnormalReport> getAbnormalReport(@Body JsonObject jsonObject);

    @POST("report/")
    Call<DetailedReport> getDetailedReport(@Body JsonObject jsonObject);

    @POST("report/")
    Call<OverLoadConductorReport> getOverLoadConductorReport(@Body JsonObject jsonObject);

    @POST("report/")
    Call<OverLoadLineAndCablesReport> getOverLoadLineAndCablesReport(@Body JsonObject jsonObject);

    @POST("report/")
    Call<OverLoadTransformerReport> getOverLoadTransformerReport(@Body JsonObject jsonObject);

    @POST("shortcircuitnew/")
    Call<JsonObject> ShortCircuit(@Body JsonObject jsonObject);

    @POST("shortcircuitbox/")
    Call<ShortCircuitBoxModel> ShortCircuitBox(@Body JsonObject jsonObject);

    @POST("report/")
    Call<ShortCircuitDetailedModel> ShortCircuitDetailed(@Body JsonObject jsonObject);

    @POST("report/")
    Call<FaultFlowDetailedModel> FaultFlowDetailed(@Body JsonObject jsonObject);

    @POST("report/")
    Call<ResponseBody> downloadExcel(@Body JsonObject jsonObject);

    @POST("networklist/")
    Call<NewConnectionModel> getNewConnectionData(@Body JsonObject jsonObject);

    @POST("DeviceUpdate/")
    Call<UpdateDeviceModel> deviceUpdate(@Body JsonObject jsonObject);

    @POST("EquipmentInfo/")
    Call<ConsumerModel> consumerData(@Body JsonObject jsonObject);

    @POST("deletefeature/")
    Call<DeleteModel> DeleteFeatures(@Body JsonObject jsonObject);

    @GET("SXST/SXSTList/")
    Call<SXSTListModel> getSXSTList();

    @POST("SXST/Samagratask_ourmanet_List/")
    Call<OrumanetNetworkListModel> getScenarioList(@Body JsonObject jsonObject);
    @POST("SXST/Samagratask_ourmanet_List/")
    Call<SamagraListModel> getSamagraList(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Breaker> getSXSTBreakerData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Fuse> getSXSTFuseData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<SpotLoad> getSXSTSpotLoadData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Switch> getSXSTSwitchData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Transformer> getSXSTTransformerData(@Body JsonObject jsonObject);

    //Pending
    @POST("SXST/SSXT_LayermodelInfo/")
    Call<ShuntReactorModel> getSXSTReactorData(@Body JsonObject jsonObject);

    //Pending
    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Battery> getSXSTBatteryData(@Body JsonObject jsonObject);

    //Pending
    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Wind> getSXSTWindData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Bus> getSXSTBusData(@Body JsonObject jsonObject);

    //Pending
    @POST("SXST/SSXT_LayermodelInfo/")
    Call<PhotoVoltaic> getSXSTPhotoVoltaicData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<ShuntCapacitor> getSXSTShuntCapacitorData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<SXSTSourceModel> getSXSTSourceData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Cable> getSXSTCableData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Overhead> getSXSTOverheadData(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<Unbalanced> getSXSTUnbalancedData(@Body JsonObject jsonObject);

    @POST("SXST/EquipmentInfo/")
    Call<EquipmentModel> getSXSTEquipment(@Body JsonObject jsonObject);

    @POST("SXST/EquipmentInfo/")
    Call<JsonObject> getSXSTConsumerClass(@Body JsonObject jsonObject);

    @POST("SXST/EquipmentInfo/")
    Call<VoltageModel> getSXSTVoltage(@Body JsonObject jsonObject);

    @POST("SXST/EquipmentInfo/")
    Call<DeviceIdModel> getSXSTDeviceId(@Body JsonObject jsonObject);

    @POST("SXST/EquipmentInfo/")
    Call<PhaseStatus> checkSXSTPhase(@Body JsonObject jsonObject);

    @POST("SXST/EquipmentInfo/")
    Call<EquipmentModel> getEquipmentDataSXST(@Body JsonObject jsonObject);

    @Multipart
    @POST("SXST/uploadSXST/")
    Call<ResponseBody> uploadSXSTFile(@Part MultipartBody.Part file);

    @POST("SXST/upload_sld/")
    Call<JsonObject> uploadSld(@Body JsonObject jsonObject);

    @GET("SXST/get_uploaded_documents/")
    Call<UploadedDocumentsModel> getUploadedDocuments(@Query("workid") String workId);

    @POST("AdminPanel/user/getRequestNumber/")
    Call<JsonObject> getDmsRequestNumber(@Body JsonObject jsonObject);

    @POST("SXST/dms_request_number/")
    Call<JsonObject> createDmsRequestNumber(@Body JsonObject jsonObject);

    @POST("SXST/dms_document_deletion/")
    Call<JsonObject> deleteDmsDocuments(@Body JsonObject jsonObject);

    @GET
    Call<ResponseBody> downloadDocument(@Url String url);

    //pending
    @POST("SXST/SXSTDeviceUpdate/")
    Call<UpdateDeviceModel> getSXSTDeviceUpdate(@Body JsonObject jsonObject);

    @POST("SXST/SXSTDelete/")
    Call<DeleteSXSTModel> deleteSXST(@Body JsonObject jsonObject);

    @POST("SXST/check_sld_uploaded/")
    Call<CheckSldUploadedModel> checkSldUploaded(@Body JsonObject jsonObject);

    @POST("SXST/sxst_finalize/")
    Call<FinalizeSXSTModel> finalizeSXST(@Body JsonObject jsonObject);

    @GET("status/{taskId}/")
    Call<JsonObject> getLoadFlowStatus(@Path("taskId") String taskId);

    @POST("SXST/SXSTDeleteFeature/")
    Call<DeleteFeature> deleteSXSTDevice(@Body JsonObject jsonObject);

    @POST("SXST/SSXT_LayermodelInfo/")
    Call<FindDeviceModel> getSXSTConnectedDevices(@Body JsonObject jsonObject);

    @POST("SXST/update_scenario_loadflow_status/")
    Call<UpdateScenarioLoadflowStatusModel> loadFlowStatus(@Body JsonObject jsonObject);

    @POST("SXST/ssxt_networkzoomtolayer/")
    Call<ZoomToLayer> getSXSTNetworkZoomToLayer(@Body JsonObject jsonObject);

    @POST("LayermodelInfo/")
    Call<FindDeviceModel> FindDevice(@Body JsonObject jsonObject);

    @GET("status/{userId}/")
    Call<SXSTStausModel> SXSTStaus(@Path("userId") String taskId);

    @POST("SXST/export_feeders_new/")
    Call<CreateSXSTModel> createSXST(@Body JsonObject jsonObject);

    @POST("AdminPanel/user/task-structure-master/")
    Call<TaskListModel> getTaskList(@Body JsonObject jsonObject);
    @POST("AdminPanel/user/task-structure-master/")
    Call<StructureListModel> getStructureList(@Body JsonObject jsonObject);
    @POST("AdminPanel/user/task-structure-master/")
    Call<LabourListModel> getLabourList(@Body JsonObject jsonObject);
    @POST("SXST/save_structure/")
    Call<SaveStructureModel> saveStructure(@Body JsonObject jsonObject);
    @POST("SXST/save_labour/")
    Call<SaveLabourModel> saveLabour(@Body JsonObject jsonObject);
    @GET("SXST/get_task_structure/")
    Call<GetTaskStructureModel> getTaskStructure(@Query("devicenumber") String deviceNumber);
    @GET("SXST/get_labour_data/")
    Call<GetLabourDataModel> getLabourData(@Query("devicenumber") String deviceNumber);
    @POST("SXST/eqpmodif-view/")
    Call<EqpModIfViewModel> getEqpModIfView(@Body JsonObject jsonObject);
    @POST("AdminPanel/user/orumanet-landing/")
    Call<OrumanetLoginModel> orumanetLogin(@Body JsonObject jsonObject);
    @POST("AdminPanel/user/save-samagra-data/")
    Call<JsonObject> saveSamagraData(@Body JsonArray jsonArray);

    @GET("status/{userId}/")
    Call<LoadFlowFesibilityModel> fesibility(@Path("userId") String taskId);

    @POST("SXST/Samagratask_ourmanet_List/")
    Call<WorkMeasurementListModel> getMeasurementWorkList(@Body JsonObject jsonObject);

    @GET("SXST/getSeatsForEmployeeCode/{employeeCode}")
    Call<JsonObject> getSeatsForEmployeeCode(@Path("employeeCode") String employeeCode);

    @GET("SXST/getLabourMaster")
    Call<LabourMasterModel> getLabourMaster(@Query("use_local") boolean useLocal);
    @GET("SXST/getTaskMasterBySbuAndCategory/{category_id}")
    Call<TaskMasterModel> getTaskMasterBySbuAndCategory(@Path("category_id") int categoryId, @Query("use_local") boolean useLocal);
    @GET("SXST/getStructureMasterForTask/{task_id}")
    Call<StructureMasterModel> getStructureMasterForTask(@Path("task_id") int taskId, @Query("use_local") boolean useLocal);

    @GET("SXST/get_materials/")
    Call<JsonObject> getMaterials(@Query("material_id") Integer materialId);

    @POST("SXST/save_material/")
    Call<JsonObject> saveMaterial(@Body JsonObject jsonObject);

     @GET("SXST/save_material/")
     Call<JsonObject> getSavedMaterials(@Query("devicenumber") String deviceNumber);


}
