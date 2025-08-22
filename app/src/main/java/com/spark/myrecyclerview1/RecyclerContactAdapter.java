package com.spark.myrecyclerview1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RecyclerContactAdapter extends RecyclerView.Adapter<RecyclerContactAdapter.ViewHolder> {

    Context context;
    ArrayList<item> arrContact;

    // ✅ Constructor
    public RecyclerContactAdapter(Context context, ArrayList<item> arrContact) {
        this.context = context;
        this.arrContact = arrContact;
    }

    public RecyclerContactAdapter(List<item> itemList) {

    }

    @NonNull
    @Override
    public RecyclerContactAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.itemview, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerContactAdapter.ViewHolder holder, int position) {
        item contact = arrContact.get(position);

        holder.img.setImageResource(contact.getImg());
        holder.txtName.setText(contact.getName());
        holder.txtEmail.setText(contact.getEmail());
    }

    @Override
    public int getItemCount() {
        return arrContact.size();
    }

    // ✅ ViewHolder class
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtEmail;
        ImageView img;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.contactName);
            txtEmail = itemView.findViewById(R.id.contactEmail);
            img = itemView.findViewById(R.id.contactImage);
        }
    }
}
