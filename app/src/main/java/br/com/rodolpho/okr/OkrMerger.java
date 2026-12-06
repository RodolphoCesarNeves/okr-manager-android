package br.com.rodolpho.okr;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** Deterministic last-write-wins merge. Deleted records remain as tombstones. */
public final class OkrMerger {
    private OkrMerger() {}

    public static JSONObject merge(JSONObject local, JSONObject remote) throws JSONException {
        validate(local);
        validate(remote);
        Map<String,OkrRecord> merged=new LinkedHashMap<>();
        addAll(merged,local.getJSONArray("records"));
        addAll(merged,remote.getJSONArray("records"));
        JSONArray records=new JSONArray();
        for(OkrRecord record:merged.values()) records.put(record.toJson());
        JSONObject out=new JSONObject();
        out.put("schemaVersion",1);
        out.put("app","OKR Manager");
        out.put("lastModified",Math.max(local.optLong("lastModified",0),remote.optLong("lastModified",0)));
        out.put("mergedAt",System.currentTimeMillis());
        out.put("records",records);
        return out;
    }

    public static void validate(JSONObject data) throws JSONException {
        if(data==null || data.optInt("schemaVersion",0)!=1 || !(data.opt("records") instanceof JSONArray))
            throw new JSONException("Arquivo JSON inválido ou versão não suportada.");
        JSONArray records=data.getJSONArray("records");
        java.util.HashSet<String> ids=new java.util.HashSet<>();
        for(int i=0;i<records.length();i++) {
            JSONObject item=records.optJSONObject(i);
            if(item==null || !item.has("id") || item.optString("id").trim().isEmpty() || !item.has("objective"))
                throw new JSONException("Registro inválido na posição "+i+".");
            if(item.optString("objective").trim().isEmpty())
                throw new JSONException("Nome da OKR vazio na posição "+i+".");
            String status=item.optString("status","Pendente");
            if(!status.equals("Pendente")&&!status.equals("Sim")&&!status.equals("Não"))
                throw new JSONException("Situação inválida na posição "+i+".");
            if(item.has("createdAt")&&item.optLong("createdAt",-1)<0)
                throw new JSONException("Data de cadastro inválida na posição "+i+".");
            if(!ids.add(item.getString("id"))) throw new JSONException("Identificador duplicado no registro "+i+".");
            if(item.has("year") && (item.optInt("year",0)<2000 || item.optInt("year",0)>2200))
                throw new JSONException("Ano inválido no registro "+i+".");
        }
    }

    private static void addAll(Map<String,OkrRecord> map,JSONArray arr)throws JSONException {
        for(int i=0;i<arr.length();i++) {
            OkrRecord incoming=OkrRecord.fromJson(arr.getJSONObject(i));
            OkrRecord old=map.get(incoming.id);
            if(old==null || incoming.updatedAt>old.updatedAt ||
                    (incoming.updatedAt==old.updatedAt && incoming.deleted && !old.deleted))
                map.put(incoming.id,incoming);
        }
    }
}
