package si.fri.macrocounter.ui.history;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.google.android.material.color.MaterialColors;

import java.util.Collections;
import java.util.List;

import si.fri.macrocounter.domain.DayTotals;

/** Stolpični graf zaužitih kalorij na dan s črtkano črto dnevnega cilja (US-06, različica Premium). */
public class CalorieChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    private List<DayTotals> days = Collections.emptyList();
    private Integer goalKcal;

    public CalorieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        density = context.getResources().getDisplayMetrics().density;
        barPaint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary));
        int error = MaterialColors.getColor(this, com.google.android.material.R.attr.colorError);
        goalPaint.setColor(error);
        goalPaint.setStyle(Paint.Style.STROKE);
        goalPaint.setStrokeWidth(2 * density);
        goalPaint.setPathEffect(new DashPathEffect(new float[]{8 * density, 6 * density}, 0));
        int onSurface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        textPaint.setColor(onSurface);
        textPaint.setTextSize(11 * density);
        axisPaint.setColor(onSurface);
        axisPaint.setStrokeWidth(1 * density);
    }

    /** @param oldestFirst dnevi od najstarejšega do najnovejšega; {@code goalKcal} je lahko {@code null} */
    public void setData(List<DayTotals> oldestFirst, @Nullable Integer goalKcal) {
        this.days = oldestFirst;
        this.goalKcal = goalKcal;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (days.isEmpty()) {
            return;
        }
        float left = 36 * density;
        float right = getWidth() - 4 * density;
        float top = 8 * density;
        float bottom = getHeight() - 20 * density;

        double max = goalKcal == null ? 0 : goalKcal;
        for (DayTotals d : days) {
            max = Math.max(max, d.getTotals().getKcal());
        }
        if (max <= 0) {
            max = 1;
        }
        max *= 1.1;

        canvas.drawLine(left, bottom, right, bottom, axisPaint);
        textPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(String.valueOf(Math.round(max)), left - 4 * density, top + 10 * density, textPaint);
        canvas.drawText("0", left - 4 * density, bottom, textPaint);

        float slot = (right - left) / days.size();
        float barWidth = slot * 0.7f;
        textPaint.setTextAlign(Paint.Align.CENTER);
        int labelEvery = days.size() > 10 ? 5 : 1;
        for (int i = 0; i < days.size(); i++) {
            DayTotals d = days.get(i);
            float centerX = left + slot * i + slot / 2;
            float height = (float) (d.getTotals().getKcal() / max) * (bottom - top);
            if (height > 0) {
                canvas.drawRect(centerX - barWidth / 2, bottom - height, centerX + barWidth / 2, bottom, barPaint);
            }
            if (i % labelEvery == 0 || i == days.size() - 1) {
                canvas.drawText(String.valueOf(d.getDate().getDayOfMonth()), centerX, bottom + 14 * density, textPaint);
            }
        }
        if (goalKcal != null) {
            float y = bottom - (float) (goalKcal / max) * (bottom - top);
            canvas.drawLine(left, y, right, y, goalPaint);
        }
    }
}
