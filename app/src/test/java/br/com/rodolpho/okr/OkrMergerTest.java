package br.com.rodolpho.okr;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class OkrMergerTest {
    private JSONObject db(String records) throws Exception {
        JSONObject o=new JSONObject();o.put("schemaVersion",1);o.put("lastModified",10);o.put("records",new JSONArray(records));return o;
    }
    @Test public void keepsUniqueRecordsFromBothSides() throws Exception {
        JSONObject a=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":1}]");
        JSONObject b=db("[{\"id\":\"b\",\"objective\":\"B\",\"updatedAt\":2}]");
        assertEquals(2,OkrMerger.merge(a,b).getJSONArray("records").length());
    }
    @Test public void newerVersionWins() throws Exception {
        JSONObject a=db("[{\"id\":\"a\",\"objective\":\"old\",\"updatedAt\":1}]");
        JSONObject b=db("[{\"id\":\"a\",\"objective\":\"new\",\"updatedAt\":2}]");
        assertEquals("new",OkrMerger.merge(a,b).getJSONArray("records").getJSONObject(0).getString("objective"));
    }
    @Test public void olderRemoteDoesNotOverwriteLocal() throws Exception {
        JSONObject a=db("[{\"id\":\"a\",\"objective\":\"local\",\"updatedAt\":8}]");
        JSONObject b=db("[{\"id\":\"a\",\"objective\":\"remote\",\"updatedAt\":3}]");
        assertEquals("local",OkrMerger.merge(a,b).getJSONArray("records").getJSONObject(0).getString("objective"));
    }
    @Test public void deletionTombstoneWinsOnTie() throws Exception {
        JSONObject a=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":2}]");
        JSONObject b=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":2,\"deleted\":true}]");
        assertTrue(OkrMerger.merge(a,b).getJSONArray("records").getJSONObject(0).getBoolean("deleted"));
    }
    @Test public void mergePreservesDifferentRecordsAndNewestMetadata() throws Exception {
        JSONObject a=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":1}]");
        JSONObject b=db("[{\"id\":\"b\",\"objective\":\"B\",\"updatedAt\":2}]");b.put("lastModified",20);
        JSONObject merged=OkrMerger.merge(a,b);
        assertEquals(20,merged.getLong("lastModified"));assertEquals(2,merged.getJSONArray("records").length());
    }
    @Test(expected=org.json.JSONException.class) public void rejectsUnknownSchema() throws Exception { OkrMerger.validate(db("[]").put("schemaVersion",99)); }
    @Test(expected=org.json.JSONException.class) public void rejectsDuplicateIds() throws Exception {
        OkrMerger.validate(db("[{\"id\":\"x\",\"objective\":\"A\"},{\"id\":\"x\",\"objective\":\"B\"}]"));
    }
    @Test(expected=org.json.JSONException.class) public void rejectsInvalidYear() throws Exception {
        OkrMerger.validate(db("[{\"id\":\"x\",\"objective\":\"A\",\"year\":1800}]"));
    }
    @Test public void mergePreservesCreationDateAndKeyResults() throws Exception {
        JSONObject a=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":2,\"createdAt\":1,\"keyResults\":\"KR1\"}]");
        JSONObject merged=OkrMerger.merge(a,db("[]"));
        JSONObject record=merged.getJSONArray("records").getJSONObject(0);
        assertEquals(1,record.getLong("createdAt"));
        assertEquals("KR1",record.getString("keyResults"));
    }

    @Test public void mergeIsIdempotentForSameSnapshot() throws Exception {
        JSONObject snapshot=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":5}]");
        JSONObject once=OkrMerger.merge(snapshot,snapshot);
        JSONObject twice=OkrMerger.merge(once,snapshot);
        assertEquals(once.getJSONArray("records").toString(),twice.getJSONArray("records").toString());
    }
    @Test public void newerDeletionWinsOverOlderUpdate() throws Exception {
        JSONObject active=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":10}]");
        JSONObject deleted=db("[{\"id\":\"a\",\"objective\":\"A\",\"updatedAt\":11,\"deleted\":true}]");
        assertTrue(OkrMerger.merge(active,deleted).getJSONArray("records").getJSONObject(0).getBoolean("deleted"));
    }
    @Test(expected=org.json.JSONException.class) public void rejectsEmptyObjective() throws Exception {
        OkrMerger.validate(db("[{\"id\":\"a\",\"objective\":\"  \"}]").put("schemaVersion",1));
    }
    @Test(expected=org.json.JSONException.class) public void rejectsUnknownStatus() throws Exception {
        OkrMerger.validate(db("[{\"id\":\"a\",\"objective\":\"A\",\"status\":\"Finalizado\"}]").put("schemaVersion",1));
    }
    @Test public void mergePreservesAnnualRollForwardOrigin() throws Exception {
        OkrRecord source=new OkrRecord("Meta anual","Plano","Finanças","Pendente","Notas",2026);
        source.status="Não";
        OkrRecord copy=OkrRecord.copyForNextYear(source);
        JSONObject snapshot=db("["+copy.toJson().toString()+"]");
        JSONObject merged=OkrMerger.merge(snapshot,db("[]"));
        OkrRecord restored=OkrRecord.fromJson(merged.getJSONArray("records").getJSONObject(0));
        assertEquals(source.id,restored.rolledFromId);
        assertEquals(2027,restored.year);
        assertEquals("Pendente",restored.status);
    }
}
