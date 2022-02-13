package network.revolutions.app.coldcloud.module;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import com.github.mikephil.charting.charts.Chart;

import network.revolutions.app.coldcloud.fragment.FragmentDashboard;

public class Module {

    public FragmentDashboard parent;
    public ScrollView scrollView = null;

    public Module(FragmentDashboard parent) {
        this.parent = parent;
    }

    public Module(FragmentDashboard parent, ScrollView scrollView) {
        this.parent = parent;
        this.scrollView = scrollView;
    }

    public void onDraw(LayoutInflater inflater, ViewGroup container) {}

    public void syncChartWithScroll(Chart chart) {
        chart.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN: {
                        scrollView.requestDisallowInterceptTouchEvent(true);
                        return false;
                    }
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_UP: {
                        scrollView.requestDisallowInterceptTouchEvent(false);
                        return false;
                    }
                }

                return false;
            }
        });
    }

    public void refresh() {}
}
