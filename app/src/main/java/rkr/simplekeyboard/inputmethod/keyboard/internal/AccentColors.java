/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package rkr.simplekeyboard.inputmethod.keyboard.internal;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.GradientDrawable;

import java.util.WeakHashMap;

import rkr.simplekeyboard.inputmethod.R;

/**
 * Recolors the accent-derived layers of an accent theme (M3E) from the user's custom color.
 * Each shape is recognised once by its original color from the theme resources, so the
 * accent can be changed again later.
 */
public final class AccentColors {
    private static final int ROLE_NONE = 0;
    private static final int ROLE_ACCENT = 1;
    private static final int ROLE_ACCENT_PRESSED = 2;
    private static final int ROLE_TONAL = 3;

    /** Content color on a bright accent. */
    public static final int ON_BRIGHT_ACCENT = 0xFF131316;

    private static final WeakHashMap<Drawable, Integer> sRoles = new WeakHashMap<>();

    private AccentColors() {}

    public static void apply(final Resources res, final int accent, final Drawable... backgrounds) {
        final int background = res.getColor(R.color.background_m3e);
        final int accentPressed = blend(accent, Color.BLACK, 0.15f);
        final int tonal = blend(accent, background, 0.65f);
        for (final Drawable d : backgrounds) {
            if (d == null) {
                continue;
            }
            d.mutate();
            if (!(d.getConstantState() instanceof DrawableContainer.DrawableContainerState)) {
                continue;
            }
            final Drawable[] children =
                    ((DrawableContainer.DrawableContainerState) d.getConstantState()).getChildren();
            for (final Drawable child : children) {
                if (!(child instanceof GradientDrawable)) {
                    continue;
                }
                final GradientDrawable shape = (GradientDrawable) child;
                final int role = roleOf(res, shape);
                if (role == ROLE_ACCENT) {
                    shape.setColor(accent);
                } else if (role == ROLE_ACCENT_PRESSED) {
                    shape.setColor(accentPressed);
                } else if (role == ROLE_TONAL) {
                    shape.setColor(tonal);
                }
            }
            d.invalidateSelf();
        }
    }

    /** Picks whichever content color (white or ink) has the higher WCAG contrast on the accent. */
    public static boolean needsDarkContent(final int accent) {
        final double accentLuminance = luminance(accent);
        final double onWhite = (luminance(Color.WHITE) + 0.05) / (accentLuminance + 0.05);
        final double onInk = (accentLuminance + 0.05) / (luminance(ON_BRIGHT_ACCENT) + 0.05);
        return onInk > onWhite;
    }

    private static double luminance(final int color) {
        return 0.2126 * channel(Color.red(color))
                + 0.7152 * channel(Color.green(color))
                + 0.0722 * channel(Color.blue(color));
    }

    private static double channel(final int value) {
        final double c = value / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int roleOf(final Resources res, final GradientDrawable shape) {
        final Integer known = sRoles.get(shape);
        if (known != null) {
            return known;
        }
        final ColorStateList colors = shape.getColor();
        int role = ROLE_NONE;
        if (colors != null) {
            final int color = colors.getDefaultColor();
            if (color == res.getColor(R.color.key_action_background_m3e)) {
                role = ROLE_ACCENT;
            } else if (color == res.getColor(R.color.key_action_pressed_background_m3e)) {
                role = ROLE_ACCENT_PRESSED;
            } else if (color == res.getColor(R.color.key_pressed_background_m3e)) {
                role = ROLE_TONAL;
            }
        }
        sRoles.put(shape, role);
        return role;
    }

    private static int blend(final int from, final int to, final float amount) {
        final float keep = 1f - amount;
        return Color.rgb(
                Math.round(Color.red(from) * keep + Color.red(to) * amount),
                Math.round(Color.green(from) * keep + Color.green(to) * amount),
                Math.round(Color.blue(from) * keep + Color.blue(to) * amount));
    }
}
