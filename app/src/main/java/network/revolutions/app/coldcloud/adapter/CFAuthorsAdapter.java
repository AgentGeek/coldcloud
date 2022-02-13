package network.revolutions.app.coldcloud.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.object.CFPost;
import network.revolutions.app.coldcloud.work.DownloadImageWork;

public class CFAuthorsAdapter extends RecyclerView.Adapter<CFAuthorsAdapter.ViewHolder> {

    private final LayoutInflater inflater;
    private final ArrayList<CFPost.Author> authors;

    public CFAuthorsAdapter(Context context, ArrayList<CFPost.Author> authors) {
        this.inflater = LayoutInflater.from(context);
        this.authors = authors;
    }

    @NonNull
    @Override
    public CFAuthorsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.row_post_author, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CFAuthorsAdapter.ViewHolder holder, int position) {
        holder.bind(authors.get(position));
    }

    @Override
    public int getItemCount() {
        return authors.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final ImageView img;
        final TextView name;

        ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.author_avatar);
            name = itemView.findViewById(R.id.author_name);
        }


        public void bind(CFPost.Author author) {
            name.setText(author.name);
            new DownloadImageWork(img).execute(author.avatar);
        }
    }
}