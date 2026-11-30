package com.codepapu.jmixpilot.view.main;

import com.codepapu.jmixpilot.ai.CopilotLlmStatus;
import com.codepapu.jmixpilot.entity.User;
import com.google.common.base.Strings;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.avatar.AvatarVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import io.jmix.aitoolsflowui.model.AiConversation;
import io.jmix.aitoolsflowui.service.AiConversationService;
import io.jmix.aitoolsflowui.view.chat.AiChatFragment;
import io.jmix.core.Messages;
import io.jmix.core.usersubstitution.CurrentUserSubstitution;
import io.jmix.flowui.Fragments;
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
 * Application shell — Lyfre-parity right dock + floating launcher.
 *
 * @author code.papu
 */
@Route("")
@ViewController(id = "jpilot_MainView")
@ViewDescriptor(path = "main-view.xml")
public class MainView extends StandardMainView {

    private static final String AI_CHAT_HUB_VIEW_ID = "aitls_AiChatHubView";
    private static final String DOC_AI_DOCKED = "jpilot-ai-docked";
    private static final String DOC_AI_TRANSITION = "jpilot-ai-dock-transition";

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
    @Autowired
    private Fragments fragments;
    @Autowired
    private AiConversationService conversationService;

    @ViewComponent
    private Span copilotProviderStatus;
    @ViewComponent
    private JmixButton openChatBtn;

    private Div aiRail;
    private Div aiDock;
    private Div launcherDock;
    private AiChatFragment chatFragment;
    private boolean aiDockOpen;

    @Subscribe
    public void onInit(final InitEvent event) {
        refreshCopilotHomeStatus();
        ensureLauncher();
    }

    @Subscribe("openChatBtn")
    public void onOpenChatBtnClick(final ClickEvent<JmixButton> event) {
        openAiDock();
    }

    private void openAiDock() {
        ensureAiDock();
        if (aiRail != null) {
            aiRail.getElement().setAttribute("data-state", "open");
            aiRail.getElement().setAttribute("data-open", "true");
        }
        aiDock.getElement().setAttribute("data-open", "true");
        aiDock.getElement().setAttribute("data-state", "open");
        aiDockOpen = true;
        setLauncherVisible(false);
        setDocumentDocked(true);
        if (chatFragment != null) {
            chatFragment.focusMessageInput();
        }
    }

    private void closeAiDock() {
        if (aiRail != null) {
            aiRail.getElement().setAttribute("data-state", "closing");
            aiRail.getElement().removeAttribute("data-open");
        }
        if (aiDock != null) {
            aiDock.getElement().removeAttribute("data-open");
            aiDock.getElement().setAttribute("data-state", "closing");
        }
        aiDockOpen = false;
        setLauncherVisible(true);
        setDocumentDocked(false);
    }

    private void setDocumentDocked(boolean docked) {
        UI pageUi = UI.getCurrent();
        pageUi.getPage().executeJs(
                "document.documentElement.classList.toggle($0, true);"
                        + "document.documentElement.classList.toggle($1, $2);"
                        + "setTimeout(function(){document.documentElement.classList.remove($0);}, 400);",
                DOC_AI_TRANSITION,
                DOC_AI_DOCKED,
                docked);
    }

    private void setLauncherVisible(boolean visible) {
        if (launcherDock != null) {
            if (visible) {
                launcherDock.getElement().setAttribute("data-open", "true");
            } else {
                launcherDock.getElement().removeAttribute("data-open");
            }
        }
    }

    private void ensureLauncher() {
        if (launcherDock != null) {
            return;
        }

        launcherDock = uiComponents.create(Div.class);
        launcherDock.addClassName("jpilot-launcher-dock");
        launcherDock.getElement().setAttribute("data-open", "true");

        Div launcherBtn = uiComponents.create(Div.class);
        launcherBtn.addClassName("jpilot-launcher-button");
        launcherBtn.getElement().setAttribute("role", "button");
        launcherBtn.getElement().setAttribute("tabindex", "0");
        launcherBtn.getElement().setAttribute("aria-label",
                messages.getMessage(getClass(), "launcher.openChat"));
        launcherBtn.addClickListener(e -> openAiDock());
        launcherBtn.getElement().addEventListener("keydown", e -> openAiDock())
                .setFilter("event.key === 'Enter' || event.key === ' '");

        Image avatar = new Image("icons/jmixpilot-64.png",
                messages.getMessage(getClass(), "brand.mark"));
        avatar.addClassName("jpilot-launcher-avatar");
        avatar.setWidth("2.25rem");
        avatar.setHeight("2.25rem");

        Span label = uiComponents.create(Span.class);
        label.addClassName("jpilot-launcher-label");
        label.setText(messages.getMessage(getClass(), "applicationTitle.text"));
        label.getElement().setAttribute("aria-hidden", "true");

        launcherBtn.add(avatar, label);
        launcherDock.add(launcherBtn);

        attachToShell(launcherDock);
    }

    private void ensureAiDock() {
        if (aiDock != null) {
            return;
        }

        aiRail = uiComponents.create(Div.class);
        aiRail.addClassName("jpilot-panel-rail");
        aiRail.getElement().setAttribute("aria-hidden", "true");

        aiDock = uiComponents.create(Div.class);
        aiDock.addClassName("jpilot-ai-dock");
        aiDock.getElement().setAttribute("role", "dialog");
        aiDock.getElement().setAttribute("aria-label",
                messages.getMessage(getClass(), "aiDrawer.title"));

        HorizontalLayout header = new HorizontalLayout();
        header.addClassName("jpilot-ai-drawer-header");
        header.setWidthFull();
        header.setPadding(false);
        header.setSpacing(false);
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        Image mark = new Image("icons/jmixpilot-64.png",
                messages.getMessage(getClass(), "brand.mark"));
        mark.addClassName("jpilot-ai-drawer-avatar");
        mark.setWidth("2.25rem");
        mark.setHeight("2.25rem");

        VerticalLayout titleStack = new VerticalLayout();
        titleStack.addClassName("jpilot-ai-drawer-title-stack");
        titleStack.setPadding(false);
        titleStack.setSpacing(false);
        titleStack.setWidthFull();

        Paragraph title = new Paragraph(messages.getMessage(getClass(), "aiDrawer.title"));
        title.addClassName("jpilot-ai-drawer-title");

        Paragraph tagline = new Paragraph(messages.getMessage(getClass(), "aiDrawer.tagline"));
        tagline.addClassName("jpilot-ai-drawer-tagline");

        titleStack.add(title, tagline);

        JmixButton expandBtn = uiComponents.create(JmixButton.class);
        expandBtn.setIcon(VaadinIcon.EXPAND_FULL.create());
        expandBtn.setThemeName("tertiary-inline icon");
        expandBtn.addClassName("jpilot-ai-drawer-icon-btn");
        expandBtn.setTitle(messages.getMessage(getClass(), "aiDrawer.openFull"));
        expandBtn.getElement().setAttribute("aria-label",
                messages.getMessage(getClass(), "aiDrawer.openFull"));
        expandBtn.addClickListener(e -> {
            closeAiDock();
            viewNavigators.view(this, AI_CHAT_HUB_VIEW_ID).navigate();
        });

        JmixButton closeBtn = uiComponents.create(JmixButton.class);
        closeBtn.setIcon(VaadinIcon.CLOSE_SMALL.create());
        closeBtn.setThemeName("tertiary-inline icon");
        closeBtn.addClassName("jpilot-ai-drawer-icon-btn");
        closeBtn.setTitle(messages.getMessage(getClass(), "aiDrawer.close"));
        closeBtn.getElement().setAttribute("aria-label",
                messages.getMessage(getClass(), "aiDrawer.close"));
        closeBtn.addClickListener(e -> closeAiDock());

        header.add(mark, titleStack, expandBtn, closeBtn);
        header.setFlexGrow(1, titleStack);

        VerticalLayout body = new VerticalLayout();
        body.addClassName("jpilot-ai-drawer-body");
        body.setPadding(false);
        body.setSpacing(false);
        body.setSizeFull();

        if (copilotLlmStatus.isChatAvailable()) {
            chatFragment = fragments.create(this, AiChatFragment.class);
            chatFragment.setTitleVisible(false);
            AiConversation conversation = conversationService.save(conversationService.create());
            chatFragment.setConversation(conversation);
            chatFragment.getContent().setSizeFull();
            body.add(chatFragment);
            body.setFlexGrow(1, chatFragment);
        } else {
            body.addClassName("jpilot-ai-drawer-body-empty");
            Span lead = uiComponents.create(Span.class);
            lead.addClassName("jpilot-ai-drawer-lead");
            lead.setText(messages.getMessage(getClass(), "aiDrawer.lead"));

            Span status = uiComponents.create(Span.class);
            status.addClassName("jpilot-copilot-provider-status");
            if (!copilotLlmStatus.isApiKeyConfigured()) {
                status.setText(messages.getMessage(getClass(), "copilotHome.providerMissingKey"));
                status.addClassName("jpilot-copilot-provider-blocked");
            } else {
                status.setText(messages.getMessage(getClass(), "copilotHome.providerUnavailable"));
                status.addClassName("jpilot-copilot-provider-blocked");
            }
            body.add(lead, status);
        }

        Paragraph privacy = new Paragraph(messages.getMessage(getClass(), "aiDrawer.privacy"));
        privacy.addClassName("jpilot-ai-drawer-privacy");

        aiDock.add(header, body, privacy);
        attachToShell(aiRail);
        attachToShell(aiDock);
    }

    private void attachToShell(Component component) {
        Component shell = getContent();
        if (shell instanceof HasComponents hasComponents) {
            hasComponents.add(component);
        } else {
            shell.getElement().appendChild(component.getElement());
        }
    }

    private void refreshCopilotHomeStatus() {
        copilotProviderStatus.removeClassName("jpilot-copilot-provider-ready");
        copilotProviderStatus.removeClassName("jpilot-copilot-provider-blocked");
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
