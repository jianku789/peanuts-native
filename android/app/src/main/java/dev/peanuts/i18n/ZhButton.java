package dev.peanuts.i18n;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Button;

/** A Button that passes every setText through Zh (ui-zh). Text without a TSV row stays as given. */
public class ZhButton extends Button {
    public ZhButton(Context c) {
        super(c);
        Zh.ensure(c);
    }

    public ZhButton(Context c, AttributeSet a) {
        super(c, a);
        Zh.ensure(c);
    }

    @Override public void setText(CharSequence text, BufferType type) {
        super.setText(Zh.t(text), type);
    }
}
