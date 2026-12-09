package br.com.rodolpho.okr;

import org.json.JSONException;
import org.json.JSONObject;
import java.util.UUID;

public class OkrRecord {
    public String id, objective, process, area, status, notes, keyResults, rolledFromId;
    public int year;
    public long createdAt, updatedAt;
    public boolean deleted;

    /** New OKRs are always created as pending. */
    public OkrRecord(String objective, String process, String area, String status, String notes, int year) {
        long now=System.currentTimeMillis();
        this.id=UUID.randomUUID().toString(); this.objective=objective; this.process=process;
        this.area=area; this.status="Pendente"; this.notes=notes; this.year=year; this.keyResults="";
        this.createdAt=now; this.updatedAt=now; this.deleted=false;
    }
    public OkrRecord(String id, String objective, String process, String area, String status, String notes, int year, long updatedAt, boolean deleted) {
        this(id, objective, process, area, status, notes, year, "", updatedAt, updatedAt, deleted);
    }
    public OkrRecord(String id, String objective, String process, String area, String status, String notes, int year,
                     String keyResults, long createdAt, long updatedAt, boolean deleted) {
        this.id=id; this.objective=objective; this.process=process; this.area=area;
        this.status=status==null||status.trim().isEmpty()?"Pendente":status;
        this.notes=notes; this.year=year; this.keyResults=keyResults==null?"":keyResults;
        this.rolledFromId=null; this.createdAt=createdAt>0?createdAt:System.currentTimeMillis();
        this.updatedAt=updatedAt>0?updatedAt:this.createdAt; this.deleted=deleted;
    }
    public JSONObject toJson() throws JSONException {
        JSONObject o=new JSONObject(); o.put("id",id); o.put("objective",objective); o.put("process",process);
        o.put("area",area); o.put("status",status); o.put("notes",notes); o.put("year",year);
        o.put("keyResults",keyResults); o.put("createdAt",createdAt); o.put("updatedAt",updatedAt);
        o.put("deleted",deleted); if(rolledFromId!=null&&!rolledFromId.isEmpty())o.put("rolledFromId",rolledFromId); return o;
    }
    /** Creates a new annual record while keeping the source record untouched. */
    public static OkrRecord copyForNextYear(OkrRecord source) {
        OkrRecord copy=new OkrRecord(source.objective,source.process,source.area,source.status,source.notes,source.year+1);
        copy.status=source.status;
        copy.keyResults=source.keyResults;
        copy.rolledFromId=source.id;
        return copy;
    }
    public static OkrRecord fromJson(JSONObject o) throws JSONException {
        long updated=o.optLong("updatedAt",0);
        OkrRecord record=new OkrRecord(o.getString("id"),o.optString("objective"),o.optString("process"),
                o.optString("area","Outros"),o.optString("status","Pendente"),o.optString("notes"),
                o.optInt("year",java.time.Year.now().getValue()),o.optString("keyResults",""),
                o.optLong("createdAt",updated),updated,o.optBoolean("deleted",false));
        record.rolledFromId=o.optString("rolledFromId",null);
        return record;
    }
}
