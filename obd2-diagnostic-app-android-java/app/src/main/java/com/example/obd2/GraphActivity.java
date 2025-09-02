
package com.example.obd2;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.List;

public class GraphActivity extends AppCompatActivity {
    public static List<Float> RPM = new ArrayList<>();
    public static List<Float> SPEED = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        LineChart rpmChart = findViewById(R.id.rpmChart);
        LineChart speedChart = findViewById(R.id.speedChart);

        LineDataSet rpmSet = new LineDataSet(entries(RPM), "RPM");
        LineDataSet spdSet = new LineDataSet(entries(SPEED), "Speed km/h");

        rpmChart.setData(new LineData(rpmSet));
        speedChart.setData(new LineData(spdSet));

        Description d1 = new Description(); d1.setText("RPM over tid"); rpmChart.setDescription(d1);
        Description d2 = new Description(); d2.setText("Hastighed over tid"); speedChart.setDescription(d2);

        rpmChart.invalidate();
        speedChart.invalidate();
    }

    private List<Entry> entries(List<Float> values) {
        List<Entry> out = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            out.add(new Entry(i, values.get(i)));
        }
        return out;
    }
}
