package br.com.rodolpho.okr;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class OkrAnalyticsTest {
    @Test public void annualSummaryCountsOnlyActiveRecordsAndSeparatesStatuses() {
        List<OkrRecord> records=new ArrayList<>();
        records.add(record("A",2026,"Sim",false));
        records.add(record("B",2026,"Pendente",false));
        records.add(record("C",2026,"Não",false));
        records.add(record("D",2026,"Sim",true));
        records.add(record("E",2025,"Sim",false));
        OkrAnalytics.AnnualSummary summary=OkrAnalytics.summarize(records,2026);
        assertEquals(3,summary.total); assertEquals(1,summary.completed);
        assertEquals(1,summary.pending); assertEquals(1,summary.notAchieved);
        assertEquals(33,summary.completionPercent);
    }

    @Test public void emptyYearHasZeroPercentAndZeroCounters() {
        OkrAnalytics.AnnualSummary summary=OkrAnalytics.summarize(new ArrayList<>(),2028);
        assertEquals(0,summary.total); assertEquals(0,summary.completionPercent);
    }

    @Test public void availableYearsAreDescendingAndIncludeCurrentAndSelected() {
        List<OkrRecord> records=Arrays.asList(record("A",2024,"Sim",false),record("B",2026,"Pendente",false),record("C",2023,"Sim",true));
        assertEquals(Arrays.asList(2028,2027,2026,2024),OkrAnalytics.availableYears(records,2028,2027));
    }

    @Test public void comparesYearWithPreviousYearInPercentagePointsAndCounts() {
        List<OkrRecord> records=Arrays.asList(
                record("A",2025,"Sim",false), record("B",2025,"Pendente",false),
                record("C",2026,"Sim",false), record("D",2026,"Sim",false),
                record("E",2026,"Não",false));
        OkrAnalytics.YearComparison comparison=OkrAnalytics.compareWithPreviousYear(records,2026);
        assertEquals(3,comparison.current.total);
        assertEquals(2,comparison.current.completed);
        assertEquals(2,comparison.previous.total);
        assertEquals(1,comparison.previous.completed);
        assertEquals(1,comparison.totalDelta);
        assertEquals(1,comparison.completedDelta);
        assertEquals(17,comparison.percentagePointDelta);
    }

    @Test public void comparisonAgainstEmptyPreviousYearUsesZeroBaseline() {
        OkrAnalytics.YearComparison comparison=OkrAnalytics.compareWithPreviousYear(
                Arrays.asList(record("A",2026,"Sim",false)),2026);
        assertEquals(100,comparison.percentagePointDelta);
        assertEquals(1,comparison.totalDelta);
    }

    private OkrRecord record(String name,int year,String status,boolean deleted){
        OkrRecord record=new OkrRecord(name,"","Saúde",status,"",year);
        record.status=status; // Represents an already-edited/imported record in this fixture.
        record.deleted=deleted;
        return record;
    }
}
