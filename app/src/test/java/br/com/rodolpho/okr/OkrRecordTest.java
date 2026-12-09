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

    @Test public void rollForwardCreatesNewYearCopyAndPreservesSource() throws Exception {
        OkrRecord source=new OkrRecord("Aprender inglês","Estudar diariamente","Educação","Pendente","Manter observações",2026);
        source.status="Não";
        source.keyResults="KR1\\nKR2";
        long originalUpdatedAt=source.updatedAt;
        OkrRecord copy=OkrRecord.copyForNextYear(source);
        assertNotEquals(source.id,copy.id);
        assertEquals(2026,source.year);
        assertEquals("Não",source.status);
        assertEquals(originalUpdatedAt,source.updatedAt);
        assertEquals(2027,copy.year);
        assertEquals("Pendente",copy.status);
        assertEquals(source.objective,copy.objective);
        assertEquals(source.process,copy.process);
        assertEquals(source.area,copy.area);
        assertEquals(source.notes,copy.notes);
        assertEquals(source.keyResults,copy.keyResults);
        assertEquals(source.id,copy.rolledFromId);
    }

    @Test public void rollForwardSourceSurvivesJsonRoundTrip() throws Exception {
        OkrRecord source=new OkrRecord("Objetivo","Processo","Saúde","Pendente","Notas",2026);
        source.status="Não";
        OkrRecord copy=OkrRecord.copyForNextYear(source);
        OkrRecord restored=OkrRecord.fromJson(new JSONObject(copy.toJson().toString()));
        assertEquals(source.id,restored.rolledFromId);
        assertEquals(2027,restored.year);
        assertEquals("Pendente",restored.status);
    }
}
