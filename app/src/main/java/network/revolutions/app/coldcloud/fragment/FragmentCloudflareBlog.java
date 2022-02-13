package network.revolutions.app.coldcloud.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.adapter.CFPostsAdapter;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.AppParameter;
import network.revolutions.app.coldcloud.object.CFPost;
import network.revolutions.app.coldcloud.ui.ViewManager;

public class FragmentCloudflareBlog extends FragmentCC implements CFPostsAdapter.PostListener {

    private ArrayList<CFPost> posts = new ArrayList<>();
    private CFPostsAdapter adapter;
    private boolean refreshing = false;
    private int page = 1;

    private RecyclerView recycler;

    private static final String BASE_URL = "https://blog.cloudflare.com";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.enableBackView = true;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_cloudflare_blog, container, false);

        recycler = root.findViewById(R.id.recycler);
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (!recyclerView.canScrollVertically(1)) {
                    page++;
                    updateList();
                }
            }
        });

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (!refreshing) updateList();
    }

    public void updateList() {
        refreshing = true;
        setLoading(true);

        CFApi.getBlogPosts(page, (success, html) -> {
            if (!success) {
                setLoading(false);
                Toast.makeText(getContext(), "Error getting blog", Toast.LENGTH_LONG).show();
                return;
            }

            parse(html);
        });
    }

    @Override
    public void onPostClicked(CFPost post) {
        Log.d("HERE", "onPostClicked: CLICKED: "+ post.title);
        ((MainActivity) getActivity()).viewManager.setView(ViewManager.VIEW_CLOUDFLARE_POST, post);
    }

    /*
        Parsing Part
     */

    private void parse(String html) {
        try {
            if (page == 1) {
                posts = new ArrayList<>();
                adapter = new CFPostsAdapter(getContext(), posts);
                adapter.setListener(this);
                recycler.setLayoutManager(new LinearLayoutManager(getContext()));
                recycler.setAdapter(adapter);
            }

            int begin = posts.size();
            parsePosts(html);
            int end = posts.size();

            if (page == 1) AppParameter.setLastPost(getContext(), posts.get(0).url);

            adapter.notifyItemRangeInserted(begin, end);
            refreshing = false;
            setLoading(false);
        } catch (Exception e) {
            setLoading(false);
            e.printStackTrace();
            Toast.makeText(getContext(), "Parsing Error", Toast.LENGTH_LONG).show();
        }
    }

    private void parsePosts(String html) {
        Document doc = Jsoup.parse(html);
        Element main = doc.select("main#main-body").first();
        Elements articles = main.select("article");

        for (Element article : articles) {
            posts.add(CFPost.parse(article));
            /*CFPost post = new CFPost();

            post.title = article.select("h2").first().text();
            post.preview = article.select(".lh-copy").first().text();
            post.url = BASE_URL + article.select("a").first().attr("href");

            post.date = article.select("p[datetime]").size() == 0 ? article.select("p[data-iso-date]").first().attr("data-iso-date") :  article.select("p[datetime]").first().attr("datetime");

            // Authors
            post.writers = new ArrayList<>();
            Elements writers = article.select("ul").first().select("li");
            for (Element writer : writers) {
                CFPost.Author author = new CFPost.Author();

                Element img = writer.select("img.author-profile-image").first();

                if (img.hasAttr("src")) author.setAvatar(img.attr("src"));
                else author.setAvatar(img.attr("data-cfsrc"));

                author.name = img.attr("alt");
                post.writers.add(author);
            }

            // tags
            post.tags = new ArrayList<>();
            Elements tags = article.select("a.dib");
            for (Element tag : tags) {
                post.tags.add(tag.text());
            }

            posts.add(post);*/
        }
    }
}
