package br.com.rodolpho.okr;

import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class OkrRecordTest {
    @Test public void newRecordAlwaysStartsPendingAndHasCreationDate() {
        long before=System.currentTimeMillis();
        OkrRecord record=new OkrRecord("Aprender Java","Estudar semanalmente","Educação","Sim","",2027);
        long after=System.currentTimeMillis();
        assertEquals("Pendente",record.status);
        assertTrue(record.createdAt>=before && record.createdAt<=after);
        assertEquals(record.createdAt,record.updatedAt);
    }
    @Test public void jsonRoundTripPreservesKeyResultsAndCreationDate() throws Exception {
        OkrRecord record=new OkrRecord("Meta","Plano","Saúde","Pendente","Notas",2027);
        record.keyResults="Correr 3 vezes\nFazer exames";
        OkrRecord restored=OkrRecord.fromJson(record.toJson());
        assertEquals(record.keyResults,restored.keyResults);
        assertEquals(record.createdAt,restored.createdAt);
        assertEquals("Pendente",restored.status);
    }
    @Test public void legacyJsonWithoutNewFieldsRemainsReadable() throws Exception {
        JSONObject old=new JSONObject(); old.put("id","legacy");old.put("objective","Meta antiga");old.put("updatedAt",123456L);old.put("year",2025);
        OkrRecord restored=OkrRecord.fromJson(old);
        assertEquals("",restored.keyResults);
        assertEquals(123456L,restored.createdAt);
        assertEquals("Pendente",restored.status);
    }
}
