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

package rkr.simplekeyboard.inputmethod.latin.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.util.Log;

/**
 * Bundled key fonts (Google Sans Flex, OFL-1.1, static instances with ROND=100).
 * Themes opt in through keyTypeface="googleSansFlex".
 */
public final class KeyFonts {
    private static final String TAG = KeyFonts.class.getSimpleName();

    /** keyTypeface enum value that selects the bundled font; see attrs.xml. */
    public static final int TYPEFACE_GOOGLE_SANS_FLEX = 16;

    private static Typeface sRegular;
    private static Typeface sBold;

    private KeyFonts() {}

    public static void init(final Context context) {
        if (sRegular != null) {
            return;
        }
        try {
            sRegular = Typeface.createFromAsset(context.getAssets(), "fonts/GoogleSansFlex-Medium.ttf");
            sBold = Typeface.createFromAsset(context.getAssets(), "fonts/GoogleSansFlex-Bold.ttf");
        } catch (final RuntimeException e) {
            Log.w(TAG, "Cannot load bundled key fonts", e);
            sRegular = null;
            sBold = null;
        }
    }

    /** Typeface for a keyTypeface enum value, or null when it is not a bundled font. */
    public static Typeface fromAttrValue(final int value) {
        if (value != TYPEFACE_GOOGLE_SANS_FLEX) {
            return null;
        }
        return sRegular != null ? sRegular : Typeface.DEFAULT;
    }

    public static boolean isBundled(final Typeface face) {
        return face != null && (face == sRegular || face == sBold);
    }

    public static boolean isBundledBold(final Typeface face) {
        return face != null && face == sBold;
    }

    /** Regular weight that matches the theme's face. */
    public static Typeface regular(final Typeface themeFace) {
        return isBundled(themeFace) ? sRegular : Typeface.DEFAULT;
    }

    /** Bold weight that matches the theme's face. */
    public static Typeface bold(final Typeface themeFace) {
        return isBundled(themeFace) ? sBold : Typeface.DEFAULT_BOLD;
    }
}
