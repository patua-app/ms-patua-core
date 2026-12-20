package com.patua.core.compliance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.patua.core.compliance.adapters.out.external.BrasilApiCnpjAdapter;
import com.patua.core.compliance.adapters.out.external.BrasilApiCnpjAdapter.CnpjResponse;
import com.patua.core.compliance.adapters.out.external.BrasilApiCnpjAdapter.SecondaryCnae;
import java.util.List;
import org.junit.jupiter.api.Test;

class BrasilApiCnpjAdapterTest {

    @Test
    void normalizesAndValidatesAlphanumericCnpj() {
        assertEquals("12ABC34501DE35", BrasilApiCnpjAdapter.normalizeCnpj("12.abc.345/01de-35"));
        assertTrue(BrasilApiCnpjAdapter.isValidCnpjFormat("12.ABC.345/01DE-35"));
        assertFalse(BrasilApiCnpjAdapter.isValidCnpjFormat("12345"));
    }

    @Test
    void detectsEligiblePrimaryAndSecondaryCnae() {
        CnpjResponse primary = new CnpjResponse("12345678000199", "Canil Teste", "ATIVA", 159802, List.of());
        assertTrue(BrasilApiCnpjAdapter.hasEligiblePetCnae(primary));

        CnpjResponse secondary = new CnpjResponse(
                "12345678000199",
                "Pet Shop Teste",
                "ATIVA",
                9999999,
                List.of(new SecondaryCnae(4789004, "Comercio varejista de animais vivos")));
        assertTrue(BrasilApiCnpjAdapter.hasEligiblePetCnae(secondary));

        CnpjResponse ineligible = new CnpjResponse("12345678000199", "Outro", "ATIVA", 6201501, List.of());
        assertFalse(BrasilApiCnpjAdapter.hasEligiblePetCnae(ineligible));
    }
}
