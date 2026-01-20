package com.unipi.demoapp;

import android.content.Context;
import android.view.*;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.widget.ArrayAdapter;

import java.util.List;

public class MessageAdapter extends ArrayAdapter<Message> {

    private String myUsername;

    public MessageAdapter(Context context, List<Message> messages, String myUsername) {
        super(context, 0, messages);
        this.myUsername = myUsername;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_message, parent, false);
        }

        Message message = getItem(position);

        TextView messageText = convertView.findViewById(R.id.messageText);
        LinearLayout container = convertView.findViewById(R.id.messageContainer);

        messageText.setText(message.text);

        if (message.sender.equals(myUsername)) {
            // ΔΙΚΟ ΜΟΥ
            container.setGravity(Gravity.END);
            messageText.setBackgroundResource(R.drawable.bg_message_me);
        } else {
            // ΑΛΛΟΥ
            container.setGravity(Gravity.START);
            messageText.setBackgroundResource(R.drawable.bg_message_other);
        }

        return convertView;
    }
}
