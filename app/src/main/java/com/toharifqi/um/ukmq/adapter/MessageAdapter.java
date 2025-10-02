package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.MessageModel;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int MSG_TYPE_SENT = 0;
    private static final int MSG_TYPE_RECEIVED = 1;

    private Context context;
    private List<MessageModel> messageList;
    private String currentUserId;

    public MessageAdapter(Context context, List<MessageModel> messageList, String currentUserId) {
        this.context = context;
        this.messageList = messageList;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == MSG_TYPE_SENT) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_message_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MessageModel message = messageList.get(position);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm a", Locale.getDefault());
        String formattedTime = sdf.format(message.getTimestamp());

        if (holder.getItemViewType() == MSG_TYPE_SENT) {
            ((SentMessageViewHolder) holder).messageTextSent.setText(message.getMessageText());
            ((SentMessageViewHolder) holder).timestampSent.setText(formattedTime);
        } else {
            ((ReceivedMessageViewHolder) holder).messageTextReceived.setText(message.getMessageText());
            ((ReceivedMessageViewHolder) holder).timestampReceived.setText(formattedTime);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    @Override
    public int getItemViewType(int position) {
        MessageModel message = messageList.get(position);
        if (message.getSenderId() != null && message.getSenderId().equals(currentUserId)) {
            return MSG_TYPE_SENT;
        } else {
            return MSG_TYPE_RECEIVED;
        }
    }

    public static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextSent;
        TextView timestampSent;

        public SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextSent = itemView.findViewById(R.id.messageTextSent);
            timestampSent = itemView.findViewById(R.id.timestampSent);
        }
    }

    public static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextReceived;
        TextView timestampReceived;

        public ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextReceived = itemView.findViewById(R.id.messageTextReceived);
            timestampReceived = itemView.findViewById(R.id.timestampReceived);
        }
    }
}
