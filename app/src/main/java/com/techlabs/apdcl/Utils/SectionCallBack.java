package com.techlabs.apdcl.Utils;

public interface SectionCallBack {
    void onSectionData(String deviceType, String deviceNumber, String cableID);
    void OnCableDataReceived(String sectionID, String phase, String fromNodeId, String fromX, String fromY, String toNodeID, String toNodeX, String toNodeY, String location, String length, String DeviceTypeLine, String DeviceLineNumber);
}
