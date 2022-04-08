package network.revolutions.app.coldcloud.object;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class Topic {

    public int id;
    public String title;
    public String slug;
    public boolean pinned;
    public boolean closed;
    public boolean solved;
    public boolean archived;
    public int views;
    public int like;
    public int replies;
    public ArrayList<String> tags;
    public String preview;
    public Category.SubCategory category;

    public static ArrayList<Topic> parse(JSONArray list, Context context) throws JSONException {
        ArrayList<Topic> done = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            done.add(parse(list.getJSONObject(i), context));
        }
        return done;
    }

    @SuppressLint("DefaultLocale")
    public static Topic parse(JSONObject data, Context context) throws JSONException {
        Topic t = new Topic();

        t.id = data.getInt("id");
        t.title = data.getString("title");
        t.slug = data.getString("slug");
        t.pinned = data.getBoolean("pinned");
        t.closed = data.getBoolean("closed");
        t.solved = data.getBoolean("has_accepted_answer");
        t.archived = data.getBoolean("archived");
        t.views = data.getInt("views");
        t.like = data.getInt("like_count");
        t.replies = data.getInt("posts_count");
        t.tags = Parser.parseStringList(data.getJSONArray("tags"));
        t.preview = data.has("excerpt") ? data.getString("excerpt").replace("&hellip;", "...") : "";

        int catId = data.getInt("category_id");
        Log.d("HERE", "parse: LOAD CAT: " +catId);
        String catName = AppParameter.getString(context, String.format("subcategory_%d", catId), "");
        String catColor = AppParameter.getString(context, String.format("subcategory_%d_color", catId), "");
        t.category = new Category.SubCategory(catId, catName, catColor);

        return t;
    }

    @SuppressLint("DefaultLocale")
    public String getViewLabel() {
        if (views < 1000) return String.valueOf(views);
        return String.format("%d.1k", views/1000);
    }

    /*{
            "fancy_title": "QoW- Win a Free Cloudflare Hoodie and a custom Cloudflare Charger - What is DNS?",
            "posts_count": 12,
            "reply_count": 6,
            "highest_post_number": 14,
            "image_url": "https://aws1.discourse-cdn.com/cloudflare/original/3X/4/a/4a8dca253b285c917681dba2cd9ebd57298dda31.jpeg",
            "created_at": "2022-03-29T15:28:41.273Z",
            "last_posted_at": "2022-04-07T18:09:08.094Z",
            "bumped": true,
            "bumped_at": "2022-04-07T18:09:08.094Z",
            "archetype": "regular",
            "unseen": false,
            "unpinned": null,
            "visible": true,
            "archived": false,
            "bookmarked": null,
            "liked": null,
        "tags_descriptions": {},

            "has_summary": false,
            "last_poster_username": "robb",
            "pinned_globally": true,
            "featured_link": null,
            "expert_post_group_names": [
        "DNSNetworkCE"
                ],
        "first_expert_post_id": 8,
            "has_accepted_answer": false,
            "can_vote": false,
            "posters": [
                    {
                        "extras": null,
                            "description": "Original Poster",
                            "user_id": 145004,
                            "primary_group_id": 41,
                            "flair_group_id": 41
                    },
                    {
                        "extras": null,
                            "description": "Frequent Poster",
                            "user_id": 214948,
                            "primary_group_id": null,
                            "flair_group_id": null
                    },
                    {
                        "extras": null,
                            "description": "Frequent Poster",
                            "user_id": 199630,
                            "primary_group_id": null,
                            "flair_group_id": null
                    },
                    {
                        "extras": null,
                            "description": "Frequent Poster",
                            "user_id": 209565,
                            "primary_group_id": null,
                            "flair_group_id": null
                    },
                    {
                        "extras": "latest",
                            "description": "Most Recent Poster",
                            "user_id": 194274,
                            "primary_group_id": null,
                            "flair_group_id": null
                    }
                ]
    },*/

}
