package com.techlabs.apdcl.Utils;

import android.os.Bundle;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.Map;

public class Args {

    public static MutableLiveData<Boolean> isSectionValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> sectionParameter = new MutableLiveData<>();

   /* Device Parameter*/
    public static MutableLiveData<Boolean> isBreakerValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> breakerParameter = new MutableLiveData<>();

    public static MutableLiveData<Boolean> isSwitchValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> switchParameter = new MutableLiveData<>();

    public static MutableLiveData<Boolean> isTransformerValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> transformerParameter = new MutableLiveData<>();

    public static MutableLiveData<Boolean> isCapacitorValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> capacitorParameter = new MutableLiveData<>();

    public static MutableLiveData<Boolean> isFuseValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> fuseParameter = new MutableLiveData<>();

    public static MutableLiveData<Boolean> isSpotloadValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> spotloadParameter = new MutableLiveData<>();
    public static MutableLiveData<Bundle> spotLoadParameter = new MutableLiveData<>();

    public static MutableLiveData<String> isPhaseValidate = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isLoadFlowBeforeValidate = new MutableLiveData<>();

    public static MutableLiveData<String> sectionTypeSelection = new MutableLiveData<>();

    public static LiveData<Boolean> getIsSectionValidate() {
        return isSectionValidate;
    }

    public static void setSectionValidate(boolean value) {
        isSectionValidate.setValue(value);
    }

    public static LiveData<Bundle> getSectionParameter() {
        return sectionParameter;
    }

    public static void setSectionParameter(Bundle bundle) {
        sectionParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getIsBreakerValidate() {
        return isBreakerValidate;
    }

    public static void setISBreakerValidate(boolean value) {
        isBreakerValidate.setValue(value);
    }

    public static LiveData<Bundle> getBreakerParameter() {
        return breakerParameter;
    }

    public static void setBreakerParameter(Bundle bundle) {
        breakerParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getIsSwitchValidate() {
        return isSwitchValidate;
    }

    public static void setIsSwitchValidate(boolean value) {
        isSwitchValidate.setValue(value);
    }

    public static LiveData<Bundle> getSwitchParameter() {
        return switchParameter;
    }

    public static void setSwitchParameter(Bundle bundle) {
        switchParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getIsTransformerValidate() {
        return isTransformerValidate;
    }

    private static final MutableLiveData<String> nscSelectedType = new MutableLiveData<>();

    public static void setIsTransformerValidate(boolean value) {
        isTransformerValidate.setValue(value);
    }

    public static LiveData<Bundle> getTransformerParameter() {
        return transformerParameter;
    }

    public static void setTransformerParameter(Bundle bundle) {
        transformerParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getIsCapacitorValidate() {
        return isCapacitorValidate;
    }

    public static void setIsCapacitorValidate(boolean value) {
        isCapacitorValidate.setValue(value);
    }

    public static LiveData<Bundle> getCapacitorParameter() {
        return capacitorParameter;
    }

    public static void setCapacitorParameter(Bundle bundle) {
        capacitorParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getIsSpotloadValidate() {
        return isSpotloadValidate;
    }

    public static void setIsSpotloadValidate(boolean value) {
        isSpotloadValidate.setValue(value);
    }

    public static LiveData<Bundle> getSpotloadParameter() {
        return spotloadParameter;
    }

    public static void setSpotloadParameter(Bundle bundle) {
        spotloadParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getIsFuseValidate() {
        return isFuseValidate;
    }

    public static void setIsFuseValidate(boolean value) {
        isFuseValidate.setValue(value);
    }

    public static LiveData<Bundle> getFuseParameter() {
        return fuseParameter;
    }

    public static void setFuseParameter(Bundle bundle) {
        fuseParameter.setValue(bundle);
    }

    public static MutableLiveData<String> networkId = new MutableLiveData<>();
    public static MutableLiveData<String> deviceNumberChanged = new MutableLiveData<>();

    public static LiveData<String> getNetworkID() {
        return networkId;
    }

    public static void setNetworkID(String value) {
        networkId.setValue(value);
    }

    public static LiveData<String> getIsPhaseValidate() {
        return isPhaseValidate;
    }

    public static void setPhaseValidate(String value) {
        isPhaseValidate.setValue(value);
    }

    public static LiveData<Boolean> getLoadFlowBeforeValidate() {
        return isLoadFlowBeforeValidate;
    }

    public static void setLoadFlowBeforeValidate(boolean value) {isLoadFlowBeforeValidate.setValue(value);}

    /* New Connection */

    public static MutableLiveData<Boolean> isNSCSectionValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nSCSectionParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCTransformerValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscTransformerParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCFuseValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscFuseParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCSwitchValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscSwitchParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCBusValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscBusParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCSectionalizerValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscSectionalizerParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCPhotovoltaicValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscPhotovoltaicParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCBatteryValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscBatteryParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCWindValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscWindParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCReactorValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscReactorParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCReclosureValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscReclosureParameter = new MutableLiveData<>();
    public static MutableLiveData<Boolean> isNSCSpotloadValidate = new MutableLiveData<>();
    public static MutableLiveData<Bundle> nscSpotloadParameter = new MutableLiveData<>();
    public static MutableLiveData<String> isNSCPhaseValidate = new MutableLiveData<>();

    public static LiveData<Boolean> getIsNSCSectionValidate() {
        return isNSCSectionValidate;
    }

    public static void setNSCSectionValidate(boolean value) {
        isNSCSectionValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCSectionParameter() {
        return nSCSectionParameter;
    }

    public static void setNSCSectionParameter(Bundle bundle) {
        nSCSectionParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsTransformerValidate() {
        return isNSCTransformerValidate;
    }

    public static void setNSCIsTransformerValidate(boolean value) {
        isNSCTransformerValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCTransformerParameter() {
        return nscTransformerParameter;
    }

    public static void setNSCTransformerParameter(Bundle bundle) {
        nscTransformerParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsFuseValidate() {
        return isNSCFuseValidate;
    }

    public static void setNSCIsFuseValidate(boolean value) {
        isNSCFuseValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCFuseParameter() {
        return nscFuseParameter;
    }

    public static void setNSCFuseParameter(Bundle bundle) {
        nscFuseParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsSwitchValidate() {
        return isNSCSwitchValidate;
    }

    public static void setNSCIsSwitchValidate(boolean value) {
        isNSCSwitchValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCSwitchParameter() {
        return nscSwitchParameter;
    }

    public static void setNSCSwitchParameter(Bundle bundle) {
        nscSwitchParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsBusValidate() {
        return isNSCBusValidate;
    }

    public static void setNSCIsBusValidate(boolean value) {
        isNSCBusValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCBusParameter() {
        return nscBusParameter;
    }

    public static void setNSCBusParameter(Bundle bundle) {
        nscBusParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsSectionalizerValidate() {
        return isNSCSectionalizerValidate;
    }

    public static void setNSCIsSectionalizerValidate(boolean value) {
        isNSCSectionalizerValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCSectionalizerParameter() {
        return nscSectionalizerParameter;
    }

    public static void setNSCSectionalizerParameter(Bundle bundle) {
        nscSectionalizerParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsPhotovoltaicValidate() {
        return isNSCPhotovoltaicValidate;
    }

    public static void setNSCIsPhotovoltaicValidate(boolean value) {
        isNSCPhotovoltaicValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCPhotovoltaicParameter() {
        return nscPhotovoltaicParameter;
    }

    public static void setNSCPhotovoltaicParameter(Bundle bundle) {
        nscPhotovoltaicParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsBatteryValidate() {
        return isNSCBatteryValidate;
    }

    public static void setNSCIsBatteryValidate(boolean value) {
        isNSCBatteryValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCBatteryParameter() {
        return nscBatteryParameter;
    }

    public static void setNSCBatteryParameter(Bundle bundle) {
        nscBatteryParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsWindValidate() {
        return isNSCWindValidate;
    }

    public static void setNSCIsWindValidate(boolean value) {
        isNSCWindValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCWindParameter() {
        return nscWindParameter;
    }

    public static void setNSCWindParameter(Bundle bundle) {
        nscWindParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsReactorValidate() {
        return isNSCReactorValidate;
    }

    public static void setNSCIsReactorValidate(boolean value) {
        isNSCReactorValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCReactorParameter() {
        return nscReactorParameter;
    }

    public static void setNSCReactorParameter(Bundle bundle) {
        nscReactorParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsReclosureValidate() {
        return isNSCReclosureValidate;
    }

    public static void setNSCIsReclosureValidate(boolean value) {
        isNSCReclosureValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCReclosureParameter() {
        return nscReclosureParameter;
    }

    public static void setNSCReclosureParameter(Bundle bundle) {
        nscReclosureParameter.setValue(bundle);
    }

    public static LiveData<Boolean> getNSCIsSpotloadValidate() {
        return isNSCSpotloadValidate;
    }

    public static void setNSCIsSpotloadValidate(boolean value) {
        isNSCSpotloadValidate.setValue(value);
    }

    public static LiveData<Bundle> getNSCSpotloadParameter() {
        return nscSpotloadParameter;
    }

    public static void setNSCSpotloadParameter(Bundle bundle) {
        nscSpotloadParameter.setValue(bundle);
    }

    public static LiveData<String> getNSCIsPhaseValidate() {
        return isNSCPhaseValidate;
    }

    public static void setNSCPhaseValidate(String value) {
        isNSCPhaseValidate.setValue(value);
    }

    public static void setNSCSelectedType(String type) {nscSelectedType.setValue(type);}
    public static LiveData<String> getNSCSelectedType() {return nscSelectedType;}

    private static final MutableLiveData<String> nscSelectedTaskName = new MutableLiveData<>();
    public static void setNSCSelectedTaskName(String taskName) {nscSelectedTaskName.setValue(taskName);}
    public static LiveData<String> getNSCSelectedTaskName() {return nscSelectedTaskName;}

    // Task dialog selection (task_name, old_task, Structure, Labour) keyed by device type for new devices or device number for existing ones
    private static final HashMap<String, JsonObject> nscTaskSelections = new HashMap<>();
    public static void setNSCTaskSelection(String key, JsonObject selection) {nscTaskSelections.put(key, selection);}
    public static JsonArray getNSCSelectedStructures(String key) {return nscTaskSelections.containsKey(key) ? nscTaskSelections.get(key).getAsJsonArray("Structure") : new JsonArray();}
    public static JsonArray getNSCSelectedLabours(String key) {return nscTaskSelections.containsKey(key) ? nscTaskSelections.get(key).getAsJsonArray("Labour") : new JsonArray();}
    public static JsonArray getNSCSelectedMaterials(String key) {return nscTaskSelections.containsKey(key) && nscTaskSelections.get(key).has("Material") ? nscTaskSelections.get(key).getAsJsonArray("Material") : new JsonArray();}
    public static void clearNSCTaskSelections() {nscTaskSelections.clear();}

    public static boolean addNSCTaskSelection(JsonObject device, String key) {
        JsonObject selection = nscTaskSelections.get(key);
        if (selection == null) {
            return false;
        }
        for (Map.Entry<String, JsonElement> entry : selection.entrySet()) {
            device.add(entry.getKey(), entry.getValue());
        }
        return true;
    }
    public static LiveData<String> getSectionTypeSelection() {
        return sectionTypeSelection;
    }

    public static void setSectionTypeSelection(String value) {
        sectionTypeSelection.setValue(value);
    }

}
