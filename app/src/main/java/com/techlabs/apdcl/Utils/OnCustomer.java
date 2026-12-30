package com.techlabs.apdcl.Utils;

import com.techlabs.apdcl.Models.Device.SpotLoad;

import java.util.List;

public interface OnCustomer {
    void onSuccess(List<SpotLoad.Output.CustomerData> updatedList);

    void onError(String message);
}
