package com.codepapu.jmixpilot.icons;

import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.IconFactory;

import java.util.Locale;

/**
 * Vaadin iconset for JmixPilot brand / AI glyphs ({@code jmixpilot-icons.js}).
 *
 * @author code.papu
 */
@JsModule("./icons/jmixpilot-icons.js")
public enum JmixpilotIcons implements IconFactory {

    LOGO,
    AI;

    @Override
    public Icon create() {
        return new Icon("jmixpilot", name().toLowerCase(Locale.ENGLISH));
    }
}
