package br.com.rodolpho.okr;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Collections;
import java.util.Comparator;

/** Native, offline-first OKR dashboard. */
public class MainActivity extends Activity {
    private static final int REQ_EXPORT=10, REQ_IMPORT=11, REQ_LINK=12;
    private static final int NAVY=Color.rgb(20,34,58), INK=Color.rgb(35,48,68), MUTED=Color.rgb(112,125,145);
    private static final int BG=Color.rgb(245,247,251), WHITE=Color.WHITE, GREEN=Color.rgb(28,133,87), BLUE=Color.rgb(55,105,190);
    private final List<OkrRecord> records=new ArrayList<>();
    private LinearLayout page, list, statsRow;
    private EditText objective, process, notes, keyResults, search, yearInput;
    private Spinner area,status,filterArea,filterStatus;
    private TextView totalValue, doneValue, pendingValue, progressLabel, emptyState, linkedLabel, yearDisplay;
    private int selectedYear=Year.now().getValue();
    private ProgressBar progressBar;
    private SharedPreferences prefs;
    private Uri linkedUri;
    private final String[] areas={"Saúde","Educação","Lazer","Finanças","Religião","Outros"};
    private final String[] statuses={"Pendente","Sim","Não"};


    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(NAVY); getWindow().setNavigationBarColor(Color.rgb(248,249,252));
        getWindow().getDecorView().setSystemUiVisibility(0);
        prefs=getSharedPreferences("okr",MODE_PRIVATE);
        String u=prefs.getString("linkedUri",null); if(u!=null) linkedUri=Uri.parse(u);
        loadLocal(); buildUi(); render();
    }

    private void buildUi(){
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(BG);
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(18),dp(18),dp(18),dp(30)); scroll.addView(page); setContentView(scroll);

        LinearLayout header=new LinearLayout(this); header.setOrientation(LinearLayout.VERTICAL); header.setPadding(dp(20),dp(20),dp(20),dp(20)); header.setBackground(bg(NAVY,22));
        LinearLayout brand=row(); TextView mark=text("◎",27,Color.WHITE); mark.setTypeface(null,Typeface.BOLD); brand.addView(mark); LinearLayout brandText=column(); TextView appName=text("NORTE  /  OKR MANAGER",12,Color.rgb(190,208,235)); appName.setTypeface(null,Typeface.BOLD); brandText.addView(appName); brandText.addView(text("PLANEJE. EXECUTE. CONQUISTE.",10,Color.rgb(150,171,204))); brand.addView(brandText); header.addView(brand);
        TextView hero=text("Seus objetivos.\nSeu ano. Sua evolução.",27,WHITE); hero.setTypeface(null,Typeface.BOLD); hero.setPadding(0,dp(22),0,dp(7)); header.addView(hero);
        header.addView(text("Transforme intenção em progresso acompanhado.",13,Color.rgb(203,214,231)));
        LinearLayout heroMeta=row();
        Button previousYear=yearNavButton("‹"); previousYear.setOnClickListener(v->changeYear(-1)); heroMeta.addView(previousYear,new LinearLayout.LayoutParams(dp(44),dp(38)));
        yearDisplay=text("ANO "+selectedYear,16,WHITE); yearDisplay.setTypeface(null,Typeface.BOLD); yearDisplay.setGravity(Gravity.CENTER); heroMeta.addView(yearDisplay,new LinearLayout.LayoutParams(0,dp(38),1));
        Button nextYear=yearNavButton("›"); nextYear.setOnClickListener(v->changeYear(1)); heroMeta.addView(nextYear,new LinearLayout.LayoutParams(dp(44),dp(38)));
        Button currentYear=yearNavButton("Hoje"); currentYear.setTextSize(10); currentYear.setOnClickListener(v->selectYear(Year.now().getValue())); heroMeta.addView(currentYear,new LinearLayout.LayoutParams(dp(58),dp(38)));
        header.addView(heroMeta,new LinearLayout.LayoutParams(-1,-2));
        Button historyButton=yearNavButton("▤  Histórico anual"); historyButton.setTextSize(12);
        historyButton.setOnClickListener(v->showAnnualHistory());
        header.addView(historyButton,margin(-1,dp(40),0,dp(10),0,0));
        page.addView(header,margin(-1,-2,0,0,0,18));

        TextView section=text("VISÃO GERAL",11,MUTED); section.setTypeface(null,Typeface.BOLD); page.addView(section,margin(-1,-2,2,0,0,8));
        statsRow=row(); page.addView(statsRow,margin(-1,-2,0,0,0,10));
        LinearLayout progressCard=card(); progressCard.setPadding(dp(16),dp(15),dp(16),dp(15));
        LinearLayout ptop=row(); TextView ptitle=text("Progresso anual",14,INK); ptitle.setTypeface(null,Typeface.BOLD); ptop.addView(ptitle,new LinearLayout.LayoutParams(0,-2,1)); progressLabel=text("0%",21,GREEN); progressLabel.setTypeface(null,Typeface.BOLD); ptop.addView(progressLabel); progressCard.addView(ptop);
        progressBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progressBar.setMax(100); progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN)); progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(229,235,242))); progressCard.addView(progressBar,margin(-1,dp(8),0,0,0,8));
        progressCard.addView(text("Percentual de objetivos concluídos no filtro atual.",11,MUTED)); page.addView(progressCard,margin(-1,-2,0,0,0,18));

        TextView actionsTitle=text("SEUS DADOS",11,MUTED); actionsTitle.setTypeface(null,Typeface.BOLD); page.addView(actionsTitle,margin(-1,-2,0,0,0,8));
        LinearLayout actions=row(); page.addView(actions,margin(-1,-2,0,0,0,6)); actionButton(actions,"↑  Exportar",BLUE,v->exportJson()); actionButton(actions,"↓  Importar",GREEN,v->importJson());
        LinearLayout sync=row(); page.addView(sync,margin(-1,-2,0,0,0,8)); actionButton(sync,"⟳  Sincronizar",NAVY,v->sync()); actionButton(sync,"⌁  Escolher arquivo",Color.rgb(94,105,124),v->linkFile());
        linkedLabel=text(linkedUri==null?"Nenhum arquivo vinculado":"Arquivo vinculado: "+shortUri(linkedUri),11,MUTED); page.addView(linkedLabel,margin(-1,-2,2,0,0,18));

        LinearLayout form=card(); form.setPadding(dp(16),dp(16),dp(16),dp(16)); page.addView(form,margin(-1,-2,0,0,0,18));
        TextView formTitle=text("Novo objetivo",19,INK); formTitle.setTypeface(null,Typeface.BOLD); form.addView(formTitle);
        form.addView(text("Cadastre o que deseja realizar e como pretende chegar lá.",12,MUTED));
        objective=field("Nome da OKR / objetivo"); process=field("Processo / como pretende alcançar"); keyResults=field("Chaves / resultados-chave (um por linha)"); notes=field("Observações adicionais");
        keyResults.setMinLines(2); keyResults.setGravity(Gravity.TOP); keyResults.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        form.addView(objective); form.addView(process); form.addView(keyResults); form.addView(notes); yearInput=field("Ano da OKR (ex.: 2027)"); yearInput.setText(String.valueOf(selectedYear)); form.addView(yearInput);
        LinearLayout selectors=row(); area=spinner(areas); selectors.addView(labeled("ÁREA DE ATUAÇÃO",area),new LinearLayout.LayoutParams(0,-2,1)); form.addView(selectors);
        form.addView(text("Toda nova OKR começa como PENDENTE. Você poderá alterar a situação depois de cadastrá-la.",11,MUTED),margin(-1,-2,0,dp(5),0,0));
        Button save=primaryButton("＋  ADICIONAR OBJETIVO"); form.addView(save,margin(-1,dp(48),0,dp(12),0,0)); save.setOnClickListener(v->saveRecord());

        LinearLayout listHeader=row(); TextView listTitle=text("Seus objetivos",20,INK); listTitle.setTypeface(null,Typeface.BOLD); listHeader.addView(listTitle,new LinearLayout.LayoutParams(0,-2,1)); TextView countBadge=chip("ACOMPANHAMENTO",Color.rgb(231,239,250),BLUE); listHeader.addView(countBadge); page.addView(listHeader,margin(-1,-2,0,0,0,10));
        search=field("⌕  Buscar objetivo, processo ou observação"); page.addView(search,margin(-1,-2,0,0,0,7));
        LinearLayout filters=row(); filterArea=spinner(new String[]{"Todas as áreas","Saúde","Educação","Lazer","Finanças","Religião","Outros"}); filterStatus=spinner(new String[]{"Todos os status","Pendente","Sim","Não"}); filters.addView(filterArea,new LinearLayout.LayoutParams(0,-2,1)); filters.addView(filterStatus,new LinearLayout.LayoutParams(0,-2,1)); page.addView(filters,margin(-1,-2,0,0,0,10));
        AdapterView.OnItemSelectedListener listener=new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?>p,View v,int pos,long id){render();}public void onNothingSelected(AdapterView<?>p){}}; filterArea.setOnItemSelectedListener(listener);filterStatus.setOnItemSelectedListener(listener);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render();}public void afterTextChanged(Editable e){}});
        list=column(); page.addView(list); emptyState=text("Ainda não há objetivos neste filtro.\nCadastre seu primeiro objetivo acima.",14,MUTED); emptyState.setGravity(Gravity.CENTER); emptyState.setPadding(dp(20),dp(30),dp(20),dp(30));
        TextView footer=text("Seus dados permanecem neste aparelho. Faça backups regularmente.",11,MUTED); footer.setGravity(Gravity.CENTER); page.addView(footer,margin(-1,-2,0,dp(20),0,0));
    }

    private Button yearNavButton(String label){
        Button b=new Button(this); b.setText(label); b.setTextColor(WHITE); b.setTextSize(18); b.setAllCaps(false); b.setPadding(0,0,0,0); b.setMinWidth(0); b.setMinimumWidth(0); b.setBackground(bg(Color.rgb(47,68,101),10)); return b;
    }
    private void changeYear(int delta){
        int target=selectedYear+delta; if(target<2000||target>2200){toast("Ano fora do intervalo permitido.");return;} selectYear(target);
    }
    private void selectYear(int year){
        selectedYear=year; if(yearDisplay!=null)yearDisplay.setText("ANO "+year);
        if(yearInput!=null)yearInput.setText(String.valueOf(year)); render();
    }

    private void showAnnualHistory(){
        List<Integer> years=OkrAnalytics.availableYears(records,Year.now().getValue(),selectedYear);
        LinearLayout content=column(); content.setPadding(dp(8),dp(4),dp(8),dp(4));
        TextView intro=text("Resumo dos objetivos por ano. Toque em um ano para abrir seus registros.",12,MUTED);
        content.addView(intro,margin(-1,-2,0,0,0,8));
        ListView yearList=new ListView(this); ArrayList<String> rows=new ArrayList<>();
        for(Integer year:years){
            OkrAnalytics.AnnualSummary summary=OkrAnalytics.summarize(records,year);
            OkrAnalytics.YearComparison comparison=OkrAnalytics.compareWithPreviousYear(records,year);
            String delta=(comparison.percentagePointDelta>0?"+":"")+comparison.percentagePointDelta+" p.p. vs "+(year-1);
            rows.add(year+"   ·   "+summary.total+" objetivos   ·   "+summary.completionPercent+"% concluídos\n"+
                    "Concluídos: "+summary.completed+"  |  Pendentes: "+summary.pending+"  |  Não atingidos: "+summary.notAchieved+"\n"+
                    "Evolução da conclusão: "+delta+"  |  Variação de objetivos: "+(comparison.totalDelta>0?"+":"")+comparison.totalDelta);
        }
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,rows){
            @Override public View getView(int position,View convertView,ViewGroup parent){
                TextView view=(TextView)super.getView(position,convertView,parent);
                view.setTextColor(INK); view.setTextSize(12); view.setLineSpacing(dp(3),1f); view.setPadding(dp(12),dp(12),dp(12),dp(12));
                view.setBackground(bg(years.get(position)==selectedYear?Color.rgb(235,242,252):WHITE,10)); return view;
            }
        };
        yearList.setAdapter(adapter); content.addView(yearList,new LinearLayout.LayoutParams(-1,dp(Math.min(420,Math.max(120,years.size()*100)))));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Histórico anual").setView(content).setNegativeButton("Fechar",null).create();
        yearList.setOnItemClickListener((parent,view,position,id)->{int year=years.get(position);dialog.dismiss();selectYear(year);});
        dialog.show();
    }

    private void render(){
        if(list==null)return; list.removeAllViews(); int done=0,pending=0,no=0,total=0; String query=search==null?"":search.getText().toString().trim().toLowerCase(Locale.ROOT);
        for(OkrRecord r:records){if(r.deleted||!matchesFilters(r,query))continue;total++;if("Sim".equals(r.status))done++;else if("Não".equals(r.status))no++;else pending++;}
        statsRow.removeAllViews(); stat(statsRow,"TOTAL",String.valueOf(total),Color.rgb(67,105,164)); stat(statsRow,"CONCLUÍDOS",String.valueOf(done),GREEN); stat(statsRow,"PENDENTES",String.valueOf(pending),Color.rgb(190,145,40)); stat(statsRow,"NÃO ATINGIDOS",String.valueOf(no),Color.rgb(185,78,78));
        int pct=total==0?0:Math.round(done*100f/total); progressLabel.setText(pct+"%"); progressBar.setProgress(pct);
        // Keep the headline honest: only "Sim" counts as achieved; "Não" and pending remain outside completion.
        List<OkrRecord> visible=new ArrayList<>();
        for(OkrRecord r:records)if(!r.deleted&&matchesFilters(r,query))visible.add(r);
        // Newest registrations first; ties are stable by objective name.
        Collections.sort(visible, new Comparator<OkrRecord>() {
            @Override public int compare(OkrRecord a,OkrRecord b) {
                int byDate=Long.compare(b.createdAt,a.createdAt);
                return byDate!=0?byDate:a.objective.compareToIgnoreCase(b.objective);
            }
        });
        for(OkrRecord r:visible)list.addView(recordCard(r));
        if(total==0)list.addView(emptyState);
    }
    private boolean matchesFilters(OkrRecord r,String q){
        if(selectedYear>0&&r.year!=selectedYear)return false;
        if(filterArea!=null&&filterArea.getSelectedItemPosition()>0&&!r.area.equals(filterArea.getSelectedItem().toString()))return false;
        if(filterStatus!=null&&filterStatus.getSelectedItemPosition()>0&&!r.status.equals(filterStatus.getSelectedItem().toString()))return false;
        return q.isEmpty()||r.objective.toLowerCase(Locale.ROOT).contains(q)||r.process.toLowerCase(Locale.ROOT).contains(q)||r.notes.toLowerCase(Locale.ROOT).contains(q)||r.keyResults.toLowerCase(Locale.ROOT).contains(q);
    }
    private View recordCard(OkrRecord r){
        int tint="Sim".equals(r.status)?Color.rgb(231,247,237):"Não".equals(r.status)?Color.rgb(255,239,239):WHITE;
        int accent="Sim".equals(r.status)?GREEN:"Não".equals(r.status)?Color.rgb(190,73,73):Color.rgb(207,165,61);
        LinearLayout card=card();card.setBackground(bg(tint,17));card.setPadding(dp(15),dp(14),dp(15),dp(13));
        LinearLayout top=row();TextView title=text(r.objective,16,INK);title.setTypeface(null,Typeface.BOLD);top.addView(title,new LinearLayout.LayoutParams(0,-2,1));top.addView(chip(displayStatus(r.status),statusColor(r.status),statusTextColor(r.status)));card.addView(top);
        LinearLayout meta=row();meta.addView(chip(r.area,Color.rgb(235,240,247),Color.rgb(76,94,119)));meta.addView(chip(String.valueOf(r.year),Color.rgb(235,240,247),Color.rgb(76,94,119)));card.addView(meta,margin(-1,-2,0,dp(7),0,5));
        TextView created=text("CADASTRADA EM  ·  "+formatDate(r.createdAt),10,MUTED);card.addView(created,margin(-1,-2,0,0,0,6));
        if(!r.process.isEmpty()){TextView p=text("ETAPAS  ·  "+r.process,12,INK);card.addView(p,margin(-1,-2,0,0,0,4));}
        if(!r.keyResults.isEmpty()){TextView k=text("RESULTADOS-CHAVE\n"+r.keyResults,11,INK);card.addView(k,margin(-1,-2,0,0,0,6));}
        if(!r.notes.isEmpty()){TextView n=text("NOTAS  ·  "+r.notes,11,MUTED);card.addView(n,margin(-1,-2,0,0,0,7));}
        View line=new View(this);line.setBackgroundColor(accent);card.addView(line,new LinearLayout.LayoutParams(-1,dp(2)));
        LinearLayout controls=row(); smallButton(controls,"Status",v->changeStatus(r));smallButton(controls,"Editar",v->editRecord(r));smallButton(controls,"Excluir",v->deleteRecord(r));card.addView(controls,margin(-1,-2,0,dp(7),0,0));
        return card;
    }
    private void stat(LinearLayout parent,String label,String value,int color){LinearLayout c=card();c.setPadding(dp(10),dp(11),dp(8),dp(11));TextView v=text(value,21,color);v.setTypeface(null,Typeface.BOLD);c.addView(v);TextView l=text(label,8,MUTED);l.setTypeface(null,Typeface.BOLD);c.addView(l);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),0,dp(2),0);parent.addView(c,p);}
    private void saveRecord(){String obj=objective.getText().toString().trim();if(obj.isEmpty()){objective.setError("Informe o nome da OKR");return;}int yr;try{yr=Integer.parseInt(yearInput.getText().toString().trim());if(yr<2000||yr>2200)throw new Exception();}catch(Exception ex){yearInput.setError("Informe um ano entre 2000 e 2200");return;}OkrRecord r=new OkrRecord(obj,process.getText().toString().trim(),area.getSelectedItem().toString(),"Pendente",notes.getText().toString().trim(),yr);r.keyResults=keyResults.getText().toString().trim();records.add(r);selectYear(yr);saveLocal();objective.setText("");process.setText("");keyResults.setText("");notes.setText("");yearInput.setText(String.valueOf(selectedYear));render();toast("OKR cadastrada como PENDENTE.");}
    private void changeStatus(OkrRecord r){
        new AlertDialog.Builder(this).setTitle("Atualizar situação").setItems(statuses,(d,w)->{
            String next=statuses[w];
            if("Não".equals(next)){
                if(r.year>=2200){applyStatus(r,"Não");toast("O OKR foi marcado como não atingido, mas não pode ser tombado após 2200.");return;}
                new AlertDialog.Builder(this).setTitle("OKR não atingida")
                    .setMessage("Deseja copiar este objetivo para "+(r.year+1)+"? O registro deste ano continuará como Não atingido, sem alterações.")
                    .setNegativeButton("Não, manter somente neste ano",(dialog,which)->applyStatus(r,"Não"))
                    .setPositiveButton("Sim, tombar para "+(r.year+1),(dialog,which)->{
                        applyStatus(r,"Não");
                        if(r.year>=2200){toast("Não é possível criar um registro após 2200.");return;}
                        if(hasRollForward(r)){toast("Este objetivo já foi tombado para "+(r.year+1)+".");return;}
                        OkrRecord copy=OkrRecord.copyForNextYear(r);
                        records.add(copy);saveLocal();selectYear(copy.year);
                        toast("Cópia criada para "+copy.year+". O histórico original foi preservado.");
                    }).show();
            } else applyStatus(r,next);
        }).setNegativeButton("Cancelar",null).show();
    }
    private void applyStatus(OkrRecord r,String status){
        r.status=status;r.updatedAt=System.currentTimeMillis();saveLocal();render();
        toast("Situação atualizada: "+displayStatus(status)+".");
    }
    private boolean hasRollForward(OkrRecord source){
        for(OkrRecord candidate:records)
            if(!candidate.deleted && source.id.equals(candidate.rolledFromId) && candidate.year==source.year+1)return true;
        return false;
    }
    private void editRecord(OkrRecord r){
        LinearLayout box=column();box.setPadding(dp(18),dp(8),dp(18),0);
        EditText o=field("Nome da OKR / objetivo"),p=field("Processo / como alcançar"),k=field("Resultados-chave (um por linha)"),n=field("Observações"),y=field("Ano");
        o.setText(r.objective);p.setText(r.process);k.setText(r.keyResults);k.setMinLines(3);k.setGravity(Gravity.TOP);k.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);n.setText(r.notes);y.setText(String.valueOf(r.year));
        Spinner a=spinner(areas),st=spinner(statuses);a.setSelection(indexOf(areas,r.area));st.setSelection(indexOf(statuses,r.status));
        box.addView(text("Cadastrada em: "+formatDate(r.createdAt),11,MUTED));box.addView(o);box.addView(p);box.addView(k);box.addView(n);box.addView(y);box.addView(labeled("Área de atuação",a));box.addView(labeled("Situação",st));
        ScrollView sc=new ScrollView(this);sc.addView(box);
        new AlertDialog.Builder(this).setTitle("Editar OKR").setView(sc).setNegativeButton("Cancelar",null).setPositiveButton("Salvar alterações",(d,w)->{
            String value=o.getText().toString().trim();int yr;try{yr=Integer.parseInt(y.getText().toString().trim());if(yr<2000||yr>2200)throw new Exception();}catch(Exception ex){toast("Ano inválido. Edite novamente.");return;}
            if(value.isEmpty()){toast("O nome da OKR não pode ficar vazio.");return;}
            String previousStatus=r.status;
            String editedStatus=st.getSelectedItem().toString();
            r.objective=value;r.process=p.getText().toString().trim();r.keyResults=k.getText().toString().trim();r.notes=n.getText().toString().trim();r.year=yr;r.area=a.getSelectedItem().toString();
            if("Não".equals(editedStatus) && !"Não".equals(previousStatus)){
                if(r.year>=2200){
                    r.status="Não";r.updatedAt=System.currentTimeMillis();saveLocal();render();
                    toast("OKR atualizada como não atingida. Não é possível tombar após 2200.");return;
                }
                new AlertDialog.Builder(this).setTitle("OKR não atingida")
                    .setMessage("Deseja copiar este objetivo para "+(r.year+1)+"? O registro deste ano ficará como Não atingido e a nova cópia começará como Pendente.")
                    .setNegativeButton("Não, manter somente neste ano",(dialog,which)->{
                        r.status="Não";r.updatedAt=System.currentTimeMillis();saveLocal();render();
                        toast("OKR atualizada como não atingida.");
                    })
                    .setPositiveButton("Sim, tombar para "+(r.year+1),(dialog,which)->{
                        r.status="Não";r.updatedAt=System.currentTimeMillis();
                        if(hasRollForward(r)){saveLocal();render();toast("Este objetivo já foi tombado para "+(r.year+1)+".");return;}
                        OkrRecord copy=OkrRecord.copyForNextYear(r);
                        records.add(copy);saveLocal();selectYear(copy.year);
                        toast("Cópia criada para "+copy.year+" como PENDENTE. O histórico original foi preservado.");
                    }).show();
            } else {
                r.status=editedStatus;r.updatedAt=System.currentTimeMillis();saveLocal();render();toast("OKR atualizada com sucesso.");
            }
        }).show();
    }
    private void deleteRecord(OkrRecord r){new AlertDialog.Builder(this).setTitle("Excluir objetivo?").setMessage("O objetivo será removido da lista e a exclusão será propagada na próxima sincronização.").setNegativeButton("Cancelar",null).setPositiveButton("Excluir",(d,w)->{r.deleted=true;r.updatedAt=System.currentTimeMillis();saveLocal();render();}).show();}

    private JSONObject database()throws JSONException{
        JSONObject o=new JSONObject();o.put("schemaVersion",1);o.put("app","OKR Manager");
        o.put("lastModified",System.currentTimeMillis());o.put("exportedAt",System.currentTimeMillis());
        o.put("records",new JSONArray());JSONArray a=o.getJSONArray("records");
        for(OkrRecord r:records)a.put(r.toJson());
        o.put("activeRecords",countActiveRecords());return o;
    }
    private int countActiveRecords(){int count=0;for(OkrRecord r:records)if(!r.deleted)count++;return count;}
    private void loadLocal(){try{String raw=prefs.getString("data",null);if(raw==null)return;JSONObject o=new JSONObject(raw);OkrMerger.validate(o);JSONArray a=o.getJSONArray("records");for(int i=0;i<a.length();i++)records.add(OkrRecord.fromJson(a.getJSONObject(i)));}catch(Exception e){toast("Dados locais não puderam ser carregados: "+e.getMessage());}}
    private void saveLocal(){try{prefs.edit().putString("data",database().toString()).apply();}catch(Exception e){toast("Falha ao salvar: "+e.getMessage());}}
    private void exportJson(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"okr_manager_backup_"+Year.now().getValue()+".json");startActivityForResult(i,REQ_EXPORT);}
    private void importJson(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,REQ_IMPORT);}
    private void linkFile(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,REQ_LINK);}
    private void unlink(){linkedUri=null;prefs.edit().remove("linkedUri").apply();linkedLabel.setText("Nenhum arquivo vinculado");toast("Arquivo desvinculado. Os dados locais foram preservados.");}
    private void sync(){if(linkedUri==null){toast("Escolha um arquivo JSON para sincronizar.");linkFile();return;}try{JSONObject remote=readJson(linkedUri);JSONObject merged=OkrMerger.merge(database(),remote);writeJson(linkedUri,merged);replaceLocal(merged);render();toast("Sincronização concluída. Dados locais e arquivo foram mesclados.");}catch(Exception e){toast("Sincronização não concluída: "+e.getMessage());}}
    private JSONObject readJson(Uri uri)throws Exception{try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new IOException("Não foi possível abrir o arquivo.");ByteArrayOutputStream out=new ByteArrayOutputStream();byte[]b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);JSONObject data=new JSONObject(out.toString("UTF-8"));OkrMerger.validate(data);return data;}}
    private void writeJson(Uri uri,JSONObject data)throws Exception{try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException("Não foi possível gravar o arquivo.");out.write(data.toString(2).getBytes(StandardCharsets.UTF_8));out.flush();}}
    private void replaceLocal(JSONObject data)throws JSONException{records.clear();JSONArray a=data.getJSONArray("records");for(int i=0;i<a.length();i++)records.add(OkrRecord.fromJson(a.getJSONObject(i)));saveLocal();}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();try{
        if(request==REQ_EXPORT){writeJson(uri,database());toast("Backup exportado com sucesso.");}
        else if(request==REQ_IMPORT){JSONObject imported=readJson(uri);JSONObject merged=OkrMerger.merge(database(),imported);replaceLocal(merged);render();toast("Importação concluída por mesclagem. Para manter sincronização futura, escolha o arquivo em 'Escolher arquivo'.");}
        else if(request==REQ_LINK){int flags=data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);if((flags&Intent.FLAG_GRANT_READ_URI_PERMISSION)==0||(flags&Intent.FLAG_GRANT_WRITE_URI_PERMISSION)==0)throw new IOException("O provedor não concedeu leitura e gravação. Escolha um arquivo com essas permissões.");getContentResolver().takePersistableUriPermission(uri,flags);linkedUri=uri;prefs.edit().putString("linkedUri",uri.toString()).apply();linkedLabel.setText("Arquivo vinculado: "+shortUri(uri));toast("Arquivo vinculado. Use Sincronizar para mesclar os dados.");}
    }catch(Exception e){toast("Operação não concluída: "+e.getMessage());}}

    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout card(){LinearLayout l=column();l.setBackground(bg(WHITE,17));return l;}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(2),0,dp(2));return t;}
    private TextView chip(String s,int color,int textColor){TextView t=text(s,10,textColor);t.setTypeface(null,Typeface.BOLD);t.setPadding(dp(9),dp(5),dp(9),dp(5));t.setBackground(bg(color,30));return t;}
    private EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextSize(13);e.setTextColor(INK);e.setHintTextColor(Color.rgb(150,160,174));e.setPadding(dp(13),dp(9),dp(13),dp(9));e.setBackground(bg(Color.rgb(247,249,252),11));LinearLayout.LayoutParams p=margin(-1,-2,0,dp(8),0,0);e.setLayoutParams(p);return e;}
    private Spinner spinner(String[] values){Spinner s=new Spinner(this);ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);s.setAdapter(a);s.setBackground(bg(Color.rgb(247,249,252),10));return s;}
    private View labeled(String title,Spinner s){LinearLayout l=column();TextView t=text(title,9,MUTED);t.setTypeface(null,Typeface.BOLD);l.addView(t);l.addView(s);return l;}
    private Button primaryButton(String label){Button b=new Button(this);b.setText(label);b.setTextColor(WHITE);b.setTextSize(14);b.setTypeface(null,Typeface.BOLD);b.setAllCaps(false);b.setMinHeight(dp(48));b.setPadding(dp(14),dp(8),dp(14),dp(8));b.setBackground(bg(NAVY,12));return b;}
    private void actionButton(LinearLayout parent,String label,int color,View.OnClickListener listener){Button b=primaryButton(label);b.setTextSize(13);b.setBackground(bg(color,12));b.setOnClickListener(listener);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);p.setMargins(dp(3),0,dp(3),0);parent.addView(b,p);}
    private void smallButton(LinearLayout parent,String label,View.OnClickListener listener){Button b=new Button(this);b.setText(label);b.setTextSize(12);b.setTypeface(null,Typeface.BOLD);b.setTextColor(BLUE);b.setAllCaps(false);b.setMinHeight(0);b.setMinimumHeight(0);b.setPadding(dp(8),0,dp(8),0);b.setBackground(bg(Color.rgb(232,239,249),10));b.setOnClickListener(listener);parent.addView(b,new LinearLayout.LayoutParams(0,dp(38),1));}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout.LayoutParams margin(int w,int h,int l,int t,int r,int b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.setMargins(dp(l),dp(t),dp(r),dp(b));return p;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private int indexOf(String[] values,String value){for(int i=0;i<values.length;i++)if(values[i].equals(value))return i;return 0;}
    private String displayStatus(String s){return "Sim".equals(s)?"Concluído":"Não".equals(s)?"Não atingido":s;}
    private int statusColor(String s){return "Sim".equals(s)?Color.rgb(204,239,215):"Não".equals(s)?Color.rgb(255,218,218):Color.rgb(255,239,190);}
    private int statusTextColor(String s){return "Sim".equals(s)?Color.rgb(25,105,65):"Não".equals(s)?Color.rgb(155,48,48):Color.rgb(130,95,20);}
    private String formatDate(long millis){return new java.text.SimpleDateFormat("dd/MM/yyyy",new Locale("pt","BR")).format(new java.util.Date(millis));}
    private String shortUri(Uri uri){String s=uri.getLastPathSegment();return s==null?"Arquivo selecionado":s;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
