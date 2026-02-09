package com.example.safetybot;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private List<ChatMessage> messageList;

    public ChatAdapter(List<ChatMessage> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage msg = messageList.get(position);
        holder.tvMessage.setText(msg.getMessage());

        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) holder.tvMessage.getLayoutParams();

        if (msg.isUser()) {
            params.gravity = android.view.Gravity.END;
            holder.tvMessage.setBackgroundColor(0xFFDCF8C6); // user message
        } else {
            params.gravity = android.view.Gravity.START;
            holder.tvMessage.setBackgroundColor(0xFFE0E0E0); // bot message
        }

        holder.tvMessage.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
        }
    }
}
