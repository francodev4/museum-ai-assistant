package com.museum.client.ui;

import com.museum.client.model.ChatSession;
import javafx.scene.control.ListCell;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.time.format.DateTimeFormatter;

public class ChatSessionCell extends ListCell<ChatSession> {
    
    @Override
    protected void updateItem(ChatSession session, boolean empty) {
        super.updateItem(session, empty);
        
        if (empty || session == null) {
            setGraphic(null);
            setText(null);
        } else {
            VBox container = new VBox(2);
            container.setStyle("-fx-padding: 5;");
            
            Label nameLabel = new Label(session.getName());
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #2c3e50;");
            
            Label timeLabel = new Label(session.getLastActivity().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
            
            container.getChildren().addAll(nameLabel, timeLabel);
            setGraphic(container);
            setText(null);
        }
    }
}
