package com.techlabs.apdcl.models.Line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.google.gson.Gson;

import org.junit.Test;

public class CableModelTest {

    @Test
    public void deserializeSxstCableResponse_handlesHarmonicModelObjectAndStringCableType() {
        String json = "{\"output\":{\"DeviceNumber\":\"CA_81837\",\"EquipmentID\":\"DEFAULT\",\"DeviceType\":1,"
                + "\"NetworkId\":\"GS004FOG06\",\"SectionId\":\"CA_49415\",\"Location\":0,\"DeviceStage\":null,"
                + "\"Flags\":\"0\",\"CableId\":\"DEFAULT\",\"Length\":\"0.000000\","
                + "\"AmpacityDeratingFactor\":\"1.000000\",\"DeviceTypeLine\":1,\"LineDeviceNumber\":\"CA_81837\","
                + "\"FromNodeId\":\"306931.3784382291_2784374.245845762\",\"FromNodeConnectorIndex\":\"0\","
                + "\"ToNodeId\":\"306930.6052068563_2784371.1577845616\",\"ToNodeConnectorIndex\":\"0\","
                + "\"FromNode_X\":306931.37842861575,\"FromNode_Y\":2784374.2457952513,"
                + "\"ToNode_X\":306930.6052068563,\"ToNode_Y\":2784371.1577845616,\"Status\":0,"
                + "\"HarmonicModel\":{\"SkinEffectA\":\"0.100000\",\"SkinEffectB\":\"1.500000\"},"
                + "\"TCCRepositoryID\":\"\",\"NominalRating\":\"100.000000\",\"FirstRating\":\"100.000000\","
                + "\"SecondRating\":\"100.000000\",\"ThirdRating\":\"100.000000\",\"FourthRating\":\"100.000000\","
                + "\"NumberOfCableInParallel\":\"1\",\"CTConnection\":\"CTUndefined\","
                + "\"OperatingTemperature\":\"45.000000\",\"Neutral1ID\":\"\",\"Neutral2ID\":\"\","
                + "\"Neutral3ID\":\"\",\"Neutral1Type\":\"CableDB\",\"Neutral2Type\":\"CableDB\","
                + "\"Neutral3Type\":\"CableDB\",\"FlowConstraintActive\":null,\"FlowConstraintUnit\":null,"
                + "\"MaximumFlow\":null,\"ReferenceID\":null,\"ProjectLayerID\":null,\"Comments\":null,"
                + "\"Favorite\":\"0\",\"LastChange\":\"1785840320\",\"ModifiedByUser\":\"User\","
                + "\"EquipStatus\":\"0\",\"WithstandRating\":\"300.000000\",\"LockImpedance\":\"0\","
                + "\"LineStyle\":\"None\",\"Manufacturer\":null,\"Standard\":\"Undefined\",\"Phase\":7,"
                + "\"UserDefinedImpedances\":\"0\",\"PositiveSequenceResistance\":\"0.400000\","
                + "\"PositiveSequenceReactance\":\"1.400000\",\"ZeroSequenceResistance\":\"0.400000\","
                + "\"ZeroSequenceReactance\":\"1.400000\",\"PositiveSequenceShuntSusceptance\":\"5.000000\","
                + "\"ZeroSequenceShuntSusceptance\":\"5.000000\",\"PositiveSequenceShuntConductance\":\"0.000000\","
                + "\"ZeroSequenceShuntConductance\":\"0.000000\",\"Frequency\":\"50.000000\","
                + "\"Temperature\":\"25.000000\",\"ImpedancesNote\":null,\"Level\":\"7.200000\","
                + "\"InsulationType\":null,\"MaterialID\":null,\"CableType\":\"SinglePhase\",\"CableSize\":null},"
                + "\"status\":200}";

        Cable cable = new Gson().fromJson(json, Cable.class);
        assertNotNull(cable);
        assertNotNull(cable.getOutput());
        assertEquals("CA_81837", cable.getOutput().getDeviceNumber());
        assertNotNull(cable.getOutput().getHarmonicModel());
        assertNull(cable.getOutput().getCableType());
        assertEquals("SinglePhase", cable.getOutput().getCableTypeRaw());
    }

    @Test
    public void deserializeLegacyCableResponse_handlesStringHarmonicModelAndIntCableType() {
        String json = "{\"output\":{\"DeviceNumber\":\"CA_1\",\"HarmonicModel\":\"0\",\"CableType\":1}}";

        Cable cable = new Gson().fromJson(json, Cable.class);
        assertNotNull(cable);
        assertNotNull(cable.getOutput());
        assertEquals("0", cable.getOutput().getHarmonicModel());
        assertEquals(Integer.valueOf(1), cable.getOutput().getCableType());
    }
}
