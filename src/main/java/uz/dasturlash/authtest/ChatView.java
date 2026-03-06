package uz.dasturlash.authtest;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChatView {
    private final Stage stage;
    private final String loggedInPhone;
    private final AuthService authService = new AuthService();
    private final ChatMessageService chatMessageService = new ChatMessageService();
    private final ObservableList<Contact> contacts = FXCollections.observableArrayList();
    private final VBox messageBox = new VBox(10);
    private final Label chatTitle = new Label("Chat");
    private final Label chatStatus = new Label("offline");
    private final Label wsInfoLabel = new Label();
    private final TextField inputField = new TextField();
    private ListView<Contact> contactListView;
    private final WsChatClient wsChatClient;

    public ChatView(Stage stage, String loggedInPhone) {
        this.stage = stage;
        this.loggedInPhone = loggedInPhone;
        seedContacts();
        this.wsChatClient = new WsChatClient(loggedInPhone, new WsChatClient.MessageListener() {
            @Override
            public void onMessage(String from, String to, String text, String timeText) {
                Platform.runLater(() -> handleIncomingMessage(from, to, text, timeText));
            }

            @Override
            public void onInfo(String infoText) {
                Platform.runLater(() -> wsInfoLabel.setText(infoText));
            }
        });
        this.wsChatClient.connect();
        this.stage.setOnCloseRequest(event -> wsChatClient.close());
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0B1220;");

        contactListView = new ListView<>(contacts);
        contactListView.setCellFactory(list -> new ContactCell());
        contactListView.setPrefWidth(320);
        contactListView.setMinWidth(320);
        contactListView.setMaxWidth(320);
        contactListView.setStyle("-fx-background-color: #111A2E; -fx-control-inner-background: #111A2E; -fx-padding: 8;");

        BorderPane sidebar = new BorderPane();
        sidebar.setPrefWidth(320);
        sidebar.setStyle("-fx-background-color: #111A2E; -fx-border-color: rgba(255,255,255,0.07); -fx-border-width: 0 1 0 0;");
        sidebar.setCenter(contactListView);

        Label sideTitle = new Label("Kontaktlar");
        sideTitle.setStyle("-fx-text-fill: #F8FAFF; -fx-font-size: 16px; -fx-font-weight: 700;");
        TextField search = new TextField();
        search.setPromptText("Qidirish...");
        search.setPrefHeight(44);
        search.setStyle("-fx-background-color: #0F182B; -fx-text-fill: #F8FAFF; -fx-prompt-text-fill: #7D8CAA; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: rgba(255,255,255,0.08);");
        VBox topSide = new VBox(10, sideTitle, search);
        topSide.setPadding(new Insets(12));
        sidebar.setTop(topSide);

        BorderPane chatPane = new BorderPane();
        chatPane.setStyle("-fx-background-color: #0F182B;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12));
        header.setStyle("-fx-background-color: #111A2E; -fx-border-color: rgba(255,255,255,0.07); -fx-border-width: 0 0 1 0;");

        Button homeBtn = smallHeaderButton("\u2190 Home");
        homeBtn.setPrefWidth(86);
        homeBtn.setOnAction(event -> openHome());

        Label personIcon = new Label("\u25CF");
        personIcon.setStyle("-fx-text-fill: #2F6BFF; -fx-font-size: 14px;");
        chatTitle.setStyle("-fx-text-fill: #F8FAFF; -fx-font-size: 17px; -fx-font-weight: 700;");
        chatStatus.setStyle("-fx-text-fill: #90E7AE; -fx-font-size: 12px;");

        VBox headText = new VBox(2, chatTitle, chatStatus);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button menuBtn = smallHeaderButton("...");
        Button callBtn = smallHeaderButton("\u260E");
        Button videoBtn = smallHeaderButton("\u25B6");
        header.getChildren().addAll(homeBtn, personIcon, headText, spacer, callBtn, videoBtn, menuBtn);

        messageBox.setPadding(new Insets(14));
        ScrollPane messagesScroll = new ScrollPane(messageBox);
        messagesScroll.setFitToWidth(true);
        messagesScroll.setStyle("-fx-background: #0F182B; -fx-background-color: #0F182B;");

        HBox inputBar = new HBox(8);
        inputBar.setAlignment(Pos.CENTER_LEFT);
        inputBar.setPadding(new Insets(12));
        inputBar.setStyle("-fx-background-color: #111A2E; -fx-border-color: rgba(255,255,255,0.07); -fx-border-width: 1 0 0 0;");

        Button attachBtn = smallHeaderButton("+");
        Button emojiBtn = smallHeaderButton(":)");
        Button sendBtn = new Button("Yuborish");
        sendBtn.setPrefHeight(44);
        sendBtn.setStyle("-fx-background-color: #2F6BFF; -fx-text-fill: #FFFFFF; -fx-font-weight: 700; -fx-background-radius: 12;");

        inputField.setPromptText("Xabar yozing...");
        inputField.setPrefHeight(44);
        inputField.setStyle("-fx-background-color: #0B1220; -fx-text-fill: #F8FAFF; -fx-prompt-text-fill: #7D8CAA; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-color: rgba(255,255,255,0.08);");
        HBox.setHgrow(inputField, Priority.ALWAYS);
        wsInfoLabel.setStyle("-fx-text-fill: #9AA7C2; -fx-font-size: 11px;");

        sendBtn.setOnAction(event -> sendMessage(contactListView.getSelectionModel().getSelectedItem()));
        inputField.setOnAction(event -> sendMessage(contactListView.getSelectionModel().getSelectedItem()));

        inputBar.getChildren().addAll(attachBtn, inputField, emojiBtn, sendBtn);
        VBox bottom = new VBox(6, wsInfoLabel, inputBar);
        bottom.setPadding(new Insets(0, 12, 10, 12));

        chatPane.setTop(header);
        chatPane.setCenter(messagesScroll);
        chatPane.setBottom(bottom);

        root.setLeft(sidebar);
        root.setCenter(chatPane);

        contactListView.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (newItem != null) {
                newItem.resetUnread();
                chatStatus.setText(newItem.online ? "online" : "offline");
                renderChat(newItem);
                contactListView.refresh();
            }
        });

        if (!contacts.isEmpty()) {
            contactListView.getSelectionModel().selectFirst();
        }

        return new Scene(root, 1180, 760);
    }

    private Button smallHeaderButton(String text) {
        Button button = new Button(text);
        button.setPrefSize(36, 36);
        button.setStyle("-fx-background-color: #0B1220; -fx-text-fill: #DCE6FF; -fx-background-radius: 12; -fx-border-color: rgba(255,255,255,0.08); -fx-border-radius: 12;");
        return button;
    }

    private void renderChat(Contact contact) {
        chatTitle.setText(contact.name);
        messageBox.getChildren().clear();

        for (Message message : contact.messages) {
            HBox row = new HBox();
            row.setAlignment(message.fromMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            VBox bubble = new VBox(4);
            bubble.setMaxWidth(460);
            bubble.setPadding(new Insets(10, 12, 8, 12));
            bubble.setStyle(message.fromMe
                    ? "-fx-background-color: #2F6BFF; -fx-background-radius: 16 16 6 16;"
                    : "-fx-background-color: #111A2E; -fx-background-radius: 16 16 16 6;");

            Label body = new Label(message.text);
            body.setWrapText(true);
            body.setStyle("-fx-text-fill: #F8FAFF; -fx-font-size: 14px;");

            Label time = new Label(message.timeText);
            time.setStyle("-fx-text-fill: #A7B4CF; -fx-font-size: 11px;");

            bubble.getChildren().addAll(body, time);
            row.getChildren().add(bubble);
            messageBox.getChildren().add(row);
        }
    }

    private void sendMessage(Contact contact) {
        String text = inputField.getText().trim();
        if (contact == null || text.isBlank()) {
            return;
        }
        String time = nowTime();
        contact.messages.add(new Message(true, text, time));
        saveMessageSafely(loggedInPhone, contact.phoneNumber, text, time);
        wsChatClient.sendMessage(contact.phoneNumber, text, time);
        inputField.clear();
        renderChat(contact);
        refreshContacts();
    }

    private void seedContacts() {
        contacts.clear();
        try {
            List<AuthService.ContactInfo> dbContacts = authService.getAllContactsExceptPhone(loggedInPhone);
            Random random = new Random();
            for (AuthService.ContactInfo info : dbContacts) {
                Contact contact = new Contact(info.fullName(), info.phoneNumber(), random.nextBoolean(), 0);
                loadHistory(contact);
                contacts.add(contact);
            }
        } catch (Exception e) {
            // Agar DB o'qishda xato bo'lsa, bo'sh ro'yxat bilan ishlaydi.
        }
    }

    private String nowTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private void openHome() {
        try {
            wsChatClient.close();
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("/uz/dasturlash/authtest/hello-view.fxml"));
            Scene homeScene = new Scene(loader.load(), 960, 540);
            stage.setScene(homeScene);
            stage.setTitle("Auth Test");
            stage.show();
        } catch (IOException e) {
            // Agar home ochilmasa hozirgi sahifada qoladi.
        }
    }

    public static final class Contact {
        private final String name;
        private final String phoneNumber;
        private final boolean online;
        private int unreadCount;
        private final List<Message> messages = new ArrayList<>();

        public Contact(String name, String phoneNumber, boolean online, int unreadCount) {
            this.name = name;
            this.phoneNumber = phoneNumber;
            this.online = online;
            this.unreadCount = unreadCount;
        }

        public String getName() {
            return name;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public boolean isOnline() {
            return online;
        }

        public int getUnreadCount() {
            return unreadCount;
        }

        public String getLastPreview() {
            if (messages.isEmpty()) {
                return "";
            }
            return messages.get(messages.size() - 1).text;
        }

        public String getLastTime() {
            if (messages.isEmpty()) {
                return "";
            }
            return messages.get(messages.size() - 1).timeText;
        }

        public void incrementUnread() {
            unreadCount++;
        }

        public void resetUnread() {
            unreadCount = 0;
        }
    }

    private static final class Message {
        private final boolean fromMe;
        private final String text;
        private final String timeText;

        private Message(boolean fromMe, String text, String timeText) {
            this.fromMe = fromMe;
            this.text = text;
            this.timeText = timeText;
        }
    }

    private void handleIncomingMessage(String from, String to, String text, String timeText) {
        if (text == null || text.isBlank()) {
            return;
        }
        if (from == null || from.isBlank()) {
            return;
        }
        if (to != null && !to.isBlank() && !loggedInPhone.equals(to)) {
            return;
        }

        Contact sender = findContactByPhone(from);
        if (sender == null) {
            sender = new Contact(from, from, true, 0);
            contacts.add(sender);
        }

        sender.messages.add(new Message(false, text, (timeText == null || timeText.isBlank()) ? nowTime() : timeText));
        saveMessageSafely(from, loggedInPhone, text, timeText);
        Contact selected = contactListView == null ? null : contactListView.getSelectionModel().getSelectedItem();
        if (selected != null && sender.phoneNumber.equals(selected.phoneNumber)) {
            renderChat(sender);
        } else {
            sender.incrementUnread();
            refreshContacts();
        }
    }

    private Contact findContactByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        for (Contact contact : contacts) {
            if (phone.equals(contact.phoneNumber)) {
                return contact;
            }
        }
        return null;
    }

    private void refreshContacts() {
        if (contactListView != null) {
            contactListView.refresh();
        }
    }

    private void loadHistory(Contact contact) {
        try {
            List<ChatMessageService.StoredMessage> history = chatMessageService.loadConversation(loggedInPhone, contact.phoneNumber);
            for (ChatMessageService.StoredMessage item : history) {
                boolean fromMe = loggedInPhone.equals(item.fromPhone());
                String time = (item.timeText() == null || item.timeText().isBlank()) ? nowTime() : item.timeText();
                contact.messages.add(new Message(fromMe, item.body(), time));
            }
        } catch (Exception e) {
            wsInfoLabel.setText("History yuklanmadi: " + e.getMessage());
        }
    }

    private void saveMessageSafely(String from, String to, String text, String timeText) {
        try {
            chatMessageService.saveMessage(from, to, text, (timeText == null || timeText.isBlank()) ? nowTime() : timeText);
        } catch (Exception e) {
            wsInfoLabel.setText("DB ga saqlanmadi: " + e.getMessage());
        }
    }
}
