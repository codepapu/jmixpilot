package com.codepapu.jmixpilot.view.main;

import com.codepapu.jmixpilot.ai.CopilotLlmStatus;
import com.codepapu.jmixpilot.entity.User;
import com.google.common.base.Strings;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Route;
import io.jmix.core.Messages;
import io.jmix.core.usersubstitution.CurrentUserSubstitution;
import io.jmix.flowui.UiComponents;
import io.jmix.flowui.ViewNavigators;
import io.jmix.flowui.app.main.StandardMainView;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.Install;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Application shell with JmixCopilot home empty / provider-status state.
 *
 * @author code.papu
 */
@Route("")
@ViewController(id = "jpilot_MainView")
@ViewDescriptor(path = "main-view.xml")
public class MainView extends StandardMainView {

    private static final String AI_CHAT_HUB_VIEW_ID = "aitls_AiChatHubView";

    @Autowired
    private Messages messages;
    @Autowired
    private UiComponents uiComponents;
    @Autowired
    private CurrentUserSubstitution currentUserSubstitution;
    @Autowired
    private CopilotLlmStatus copilotLlmStatus;
    @Autowired
    private ViewNavigators viewNavigators;

    @ViewComponent
    private Span copilotProviderStatus;
    @ViewComponent
    private JmixButton openChatBtn;

    @Subscribe
    public void onInit(final InitEvent event) {
        refreshCopilotHomeStatus();
    }

    @Subscribe("openChatBtn")
    public void onOpenChatBtnClick(final ClickEvent<JmixButton> event) {
        viewNavigators.view(this, AI_CHAT_HUB_VIEW_ID).navigate();
    }

    private void refreshCopilotHomeStatus() {
        copilotProviderStatus.removeClassName("jpilot-copilot-provider-ready");
        copilotProviderStatus.removeClassName("jpilot-copilot-provider-blocked");
        // Prefer key presence: Spring AI may still create a ChatClient with a blank key.
        openChatBtn.setEnabled(true);

        if (!copilotLlmStatus.isApiKeyConfigured()) {
            copilotProviderStatus.setText(messages.getMessage(getClass(), "copilotHome.providerMissingKey"));
            copilotProviderStatus.addClassName("jpilot-copilot-provider-blocked");
            return;
        }

        if (copilotLlmStatus.isChatAvailable()) {
            copilotProviderStatus.setText(messages.getMessage(getClass(), "copilotHome.providerReady"));
            copilotProviderStatus.addClassName("jpilot-copilot-provider-ready");
            return;
        }

        copilotProviderStatus.setText(messages.getMessage(getClass(), "copilotHome.providerUnavailable"));
        copilotProviderStatus.addClassName("jpilot-copilot-provider-blocked");
    }

    @Install(to = "userMenu", subject = "buttonRenderer")
    private Component userMenuButtonRenderer(final UserDetails userDetails) {
        if (!(userDetails instanceof User user)) {
            return null;
        }

        String userName = generateUserName(user);

        Div content = uiComponents.create(Div.class);
        content.setClassName("user-menu-button-content");

        Avatar avatar = createAvatar(userName);

        Span name = uiComponents.create(Span.class);
        name.setText(userName);
        name.setClassName("user-menu-text");

        content.add(avatar, name);

        if (isSubstituted(user)) {
            Span subtext = uiComponents.create(Span.class);
            subtext.setText(messages.getMessage("userMenu.substituted"));
            subtext.setClassName("user-menu-subtext");

            content.add(subtext);
        }

        return content;
    }

    @Install(to = "userMenu", subject = "headerRenderer")
    private Component userMenuHeaderRenderer(final UserDetails userDetails) {
        if (!(userDetails instanceof User user)) {
            return null;
        }

        Div content = uiComponents.create(Div.class);
        content.setClassName("user-menu-header-content");

        String name = generateUserName(user);

        Avatar avatar = createAvatar(name);
        avatar.addThemeVariants(AvatarVariant.LARGE);

        Span text = uiComponents.create(Span.class);
        text.setText(name);
        text.setClassName("user-menu-text");

        content.add(avatar, text);

        if (name.equals(user.getUsername())) {
            text.addClassName("user-menu-text-subtext");
        } else {
            Span subtext = uiComponents.create(Span.class);
            subtext.setText(user.getUsername());
            subtext.setClassName("user-menu-subtext");

            content.add(subtext);
        }

        return content;
    }

    private Avatar createAvatar(String fullName) {
        Avatar avatar = uiComponents.create(Avatar.class);
        avatar.setName(fullName);
        avatar.getElement().setAttribute("tabindex", "-1");
        avatar.setClassName("user-menu-avatar");

        return avatar;
    }

    private String generateUserName(User user) {
        String userName = String.format("%s %s",
                        Strings.nullToEmpty(user.getFirstName()),
                        Strings.nullToEmpty(user.getLastName()))
                .trim();

        return userName.isEmpty() ? user.getUsername() : userName;
    }

    private boolean isSubstituted(User user) {
        UserDetails authenticatedUser = currentUserSubstitution.getAuthenticatedUser();
        return user != null && !authenticatedUser.getUsername().equals(user.getUsername());
    }
}
