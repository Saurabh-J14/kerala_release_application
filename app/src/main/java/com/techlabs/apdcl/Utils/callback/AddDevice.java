package com.techlabs.apdcl.Utils.callback;

import com.google.gson.JsonObject;

public interface AddDevice {
    void addDevice(String sectionType, JsonObject jsonObject);
}
