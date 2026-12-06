/* SPDX-License-Identifier: AGPL-3.0-or-later */
package io.github.vastcoreos.dockbg.base;

import io.github.libxposed.api.XposedInterface;
import io.github.lingqiqi5211.ezhooktool.xposed.EzXposed;

/** 极简版 BaseLoad：只提供移植代码用到的框架信息。 */
public final class BaseLoad {
    private BaseLoad() { }

    public static XposedInterface getXposed() {
        try {
            return EzXposed.getBase();
        } catch (Throwable unavailable) {
            return null;
        }
    }
}
