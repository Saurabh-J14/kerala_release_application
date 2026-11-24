package com.techlabs.apdcl.models.sxst;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * SXST/get_materials/ response item.
 * With ?material_id=… the server returns { result_flag, result_message, material: {…} };
 * without it, a list of the same Material objects.
 */
public class MaterialModel {

    public static class Material {
        @SerializedName("id") @Expose private Integer id;
        @SerializedName("material_code") @Expose private String materialCode;
        @SerializedName("material_name") @Expose private String materialName;
        @SerializedName("material_descr") @Expose private String materialDescr;
        @SerializedName("mst_material_group_id") @Expose private Integer mstMaterialGroupId;
        @SerializedName("mst_stock_uom_id") @Expose private Integer mstStockUomId;
        @SerializedName("is_individually_trackable") @Expose private String isIndividuallyTrackable;
        @SerializedName("is_splittable") @Expose private String isSplittable;
        @SerializedName("is_alternate_supported") @Expose private String isAlternateSupported;
        @SerializedName("is_conversion_applicable") @Expose private String isConversionApplicable;
        @SerializedName("conversion_factor") @Expose private String conversionFactor;
        @SerializedName("start_date") @Expose private String startDate;
        @SerializedName("end_date") @Expose private String endDate;
        @SerializedName("rate") @Expose private String rate;               // list items only
        @SerializedName("rate_source") @Expose private String rateSource;  // list items only
        @SerializedName("mst_stock_uom") @Expose private StockUom mstStockUom;
        @SerializedName("mst_material_group") @Expose private MaterialGroup mstMaterialGroup;
        @SerializedName("mst_material_rates") @Expose private List<MaterialRate> mstMaterialRates;

        public Integer getId() { return id; }
        public String getMaterialCode() { return materialCode; }
        public String getMaterialName() { return materialName; }
        public String getMaterialDescr() { return materialDescr; }
        public Integer getMstMaterialGroupId() { return mstMaterialGroupId; }
        public Integer getMstStockUomId() { return mstStockUomId; }
        public String getIsIndividuallyTrackable() { return isIndividuallyTrackable; }
        public String getIsSplittable() { return isSplittable; }
        public String getIsAlternateSupported() { return isAlternateSupported; }
        public String getIsConversionApplicable() { return isConversionApplicable; }
        public String getConversionFactor() { return conversionFactor; }
        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
        // quantity chosen in Material Details (app only, not from the API)
        private transient int qty = 1;
        public int getQty() { return qty; }
        public void setQty(int qty) { this.qty = qty; }

        /** "₹ 450.00" from the top-level rate, else the open-ended mst_material_rates entry; null if none. */
        public String getDisplayRate() {
            String raw = rate;
            if (raw == null && mstMaterialRates != null && !mstMaterialRates.isEmpty()) {
                MaterialRate current = mstMaterialRates.get(0);
                for (MaterialRate r : mstMaterialRates) {
                    if (r.getEndDate() == null) { current = r; break; }
                }
                raw = current.getRate();
            }
            if (raw == null) return null;
            try {
                return String.format(java.util.Locale.US, "₹ %.2f", Double.parseDouble(raw));
            } catch (NumberFormatException e) {
                return raw;
            }
        }

        public String getRate() { return rate; }
        public String getRateSource() { return rateSource; }
        public StockUom getMstStockUom() { return mstStockUom; }
        public MaterialGroup getMstMaterialGroup() { return mstMaterialGroup; }
        public List<MaterialRate> getMstMaterialRates() { return mstMaterialRates; }
    }

    public static class StockUom {
        @SerializedName("id") @Expose private Integer id;
        @SerializedName("uom_code") @Expose private String uomCode;
        @SerializedName("is_roundable") @Expose private String isRoundable;

        public Integer getId() { return id; }
        public String getUomCode() { return uomCode; }
        public String getIsRoundable() { return isRoundable; }
    }

    public static class MaterialGroup {
        @SerializedName("id") @Expose private Integer id;
        @SerializedName("material_group_code") @Expose private String materialGroupCode;
        @SerializedName("material_group_name") @Expose private String materialGroupName;

        public Integer getId() { return id; }
        public String getMaterialGroupCode() { return materialGroupCode; }
        public String getMaterialGroupName() { return materialGroupName; }
    }

    public static class MaterialRate {
        @SerializedName("id") @Expose private Integer id;
        @SerializedName("mst_material_id") @Expose private Integer mstMaterialId;
        @SerializedName("mst_material_rate_type_id") @Expose private Integer mstMaterialRateTypeId;
        @SerializedName("rate") @Expose private String rate;
        @SerializedName("rate_source") @Expose private String rateSource;
        @SerializedName("start_date") @Expose private String startDate;
        @SerializedName("end_date") @Expose private String endDate;

        public Integer getId() { return id; }
        public Integer getMstMaterialId() { return mstMaterialId; }
        public Integer getMstMaterialRateTypeId() { return mstMaterialRateTypeId; }
        public String getRate() { return rate; }
        public String getRateSource() { return rateSource; }
        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
    }
}
