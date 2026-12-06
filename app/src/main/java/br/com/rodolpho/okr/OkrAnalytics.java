package br.com.rodolpho.okr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

/** Pure annual aggregation used by the dashboard and historical comparison. */
public final class OkrAnalytics {
    private OkrAnalytics() {}

    public static final class AnnualSummary {
        public final int year, total, completed, pending, notAchieved, completionPercent;
        AnnualSummary(int year, int total, int completed, int pending, int notAchieved) {
            this.year=year; this.total=total; this.completed=completed; this.pending=pending;
            this.notAchieved=notAchieved;
            this.completionPercent=total==0?0:Math.round(completed*100f/total);
        }
    }

    public static AnnualSummary summarize(List<OkrRecord> records, int year) {
        int total=0, completed=0, pending=0, notAchieved=0;
        if(records!=null) for(OkrRecord record:records) {
            if(record==null || record.deleted || record.year!=year) continue;
            total++;
            if("Sim".equals(record.status)) completed++;
            else if("Não".equals(record.status)) notAchieved++;
            else pending++;
        }
        return new AnnualSummary(year,total,completed,pending,notAchieved);
    }

    /** Year-over-year comparison; percentageDelta is measured in percentage points. */
    public static final class YearComparison {
        public final AnnualSummary current, previous;
        public final int totalDelta, completedDelta, pendingDelta, notAchievedDelta, percentagePointDelta;
        YearComparison(AnnualSummary current, AnnualSummary previous) {
            this.current=current; this.previous=previous;
            this.totalDelta=current.total-previous.total;
            this.completedDelta=current.completed-previous.completed;
            this.pendingDelta=current.pending-previous.pending;
            this.notAchievedDelta=current.notAchieved-previous.notAchieved;
            this.percentagePointDelta=current.completionPercent-previous.completionPercent;
        }
    }

    public static YearComparison compareWithPreviousYear(List<OkrRecord> records, int year) {
        return new YearComparison(summarize(records, year), summarize(records, year-1));
    }

    /** Returns all years represented by active records, plus the current/selected year. */
    public static List<Integer> availableYears(List<OkrRecord> records, int currentYear, int selectedYear) {
        TreeSet<Integer> years=new TreeSet<>(Collections.reverseOrder());
        years.add(currentYear); years.add(selectedYear);
        if(records!=null) for(OkrRecord record:records)
            if(record!=null && !record.deleted && record.year>=2000 && record.year<=2200) years.add(record.year);
        return new ArrayList<>(years);
    }
}
