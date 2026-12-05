package eu.inloop.screeninfo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import androidx.core.content.ContextCompat;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;
import java.util.Locale;

/**
 * Created by miroslavmichalec on 14/09/15.
 */
public class WidthBox
        extends View {

    private static final String AXIS_TEXT_FORMAT = "%dpx (%ddp)  ~ %.1f\" (%.1fcm)";

    // far enough from the edges to stay clear of rounded display corners
    private static final int DIMEN_LINE_MARGIN = 52;
    private static final int DIMEN_LINE_DESC_MARGIN = DIMEN_LINE_MARGIN + 5;

    // arrowheads at the ends of the dimension lines, in dp
    private static final int ARROW_LENGTH = 12;
    private static final int ARROW_HALF_WIDTH = 4;

    private int mWidth;
    private int mWidthDp;
    private int mHeight;
    private int mHeightDp;

    private float mWidthInches;
    private float mHeightInches;

    private Paint mPaint;
    private final Path mArrowPath = new Path();

    private float mDensity;

    public WidthBox(Context context) {
        super(context);
        init();
    }

    public WidthBox(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public WidthBox(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        mDensity = getContext().getResources().getDisplayMetrics().density;

        mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setStrokeWidth(2);
        mPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        mPaint.setColor(ContextCompat.getColor(getContext(), R.color.primary_dark));
        mPaint.setStrokeWidth(1 * mDensity);

        mPaint.setTextSize(16 * mDensity);

        float verticalLineX = mWidth - (DIMEN_LINE_MARGIN * mDensity);
        float horizontalLineY = mHeight - (DIMEN_LINE_MARGIN * mDensity);

        canvas.drawLine(verticalLineX, 0, verticalLineX, mHeight, mPaint);
        canvas.drawLine(0, horizontalLineY, mWidth, horizontalLineY, mPaint);

        // arrow tips touch the edges of the measured area
        drawArrowHead(canvas, verticalLineX, 0, 0, 1);
        drawArrowHead(canvas, verticalLineX, mHeight, 0, -1);
        drawArrowHead(canvas, 0, horizontalLineY, 1, 0);
        drawArrowHead(canvas, mWidth, horizontalLineY, -1, 0);

        canvas.save();
        canvas.rotate(270, mWidth - (DIMEN_LINE_DESC_MARGIN * mDensity), mHeight / 2);
        canvas.drawText(
                String.format(Locale.getDefault(), AXIS_TEXT_FORMAT, mHeight, mHeightDp, mHeightInches, mHeightInches * MainActivity.CM_PER_INCH),
                mWidth - (DIMEN_LINE_DESC_MARGIN * mDensity),
                mHeight / 2,
                mPaint);
        canvas.restore();

        canvas.drawText(
                String.format(Locale.getDefault(), AXIS_TEXT_FORMAT, mWidth, mWidthDp, mWidthInches, mWidthInches * MainActivity.CM_PER_INCH),
                mWidth / 2,
                mHeight - (DIMEN_LINE_DESC_MARGIN * mDensity),
                mPaint);
    }

    /**
     * Draws a filled arrowhead with its tip at (tipX, tipY), pointing against the direction (dirX, dirY).
     */
    private void drawArrowHead(Canvas canvas, float tipX, float tipY, float dirX, float dirY) {
        float baseX = tipX + dirX * ARROW_LENGTH * mDensity;
        float baseY = tipY + dirY * ARROW_LENGTH * mDensity;
        float halfWidthX = -dirY * ARROW_HALF_WIDTH * mDensity;
        float halfWidthY = dirX * ARROW_HALF_WIDTH * mDensity;

        mArrowPath.reset();
        mArrowPath.moveTo(tipX, tipY);
        mArrowPath.lineTo(baseX + halfWidthX, baseY + halfWidthY);
        mArrowPath.lineTo(baseX - halfWidthX, baseY - halfWidthY);
        mArrowPath.close();
        canvas.drawPath(mArrowPath, mPaint);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        mWidth = w;
        mHeight = h;
        mWidthDp = (int) (w / mDensity);
        mHeightDp = (int) (h / mDensity);

        if (!isInEditMode()) {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            mWidthInches = mWidth / dm.xdpi;
            mHeightInches = mHeight / dm.ydpi;
        }
    }
}
