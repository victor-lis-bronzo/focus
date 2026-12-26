package dev.focus.fake;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** Shows one invented screen, chosen with `am start ... --es screen reels`. */
public class FakeActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        show(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        show(intent);
    }

    private void show(Intent intent) {
        String screen = intent.getStringExtra("screen");
        boolean youtube = getPackageName().contains("youtube");
        // Links stand for the ones Focus opens: direct and search.
        if (intent.getData() != null) screen = youtube ? "search" : "direct";
        show(screen != null ? screen : youtube ? "home" : "feed");
    }

    private void show(String screen) {
        if (screen.equals("floatfeed")) { floatingFeed(); return; }
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setKeepScreenOn(true);
        page.addView(label(View.NO_ID, "SEGREDO " + screen));
        switch (screen) {
            case "feed": tabs(page, R.id.feed_tab); break;
            case "longfeed": longFeed(page, R.id.reels_tray_container, 0); break;
            case "longfeedrenamed": longFeed(page, R.id.renamed_row, 0); break;
            case "longfeeddown": longFeed(page, R.id.reels_tray_container, 6); break;
            case "reels": tabs(page, R.id.clips_tab); break;
            case "explore": tabs(page, R.id.search_tab); break;
            case "profile": tabs(page, R.id.profile_tab); break;
            case "direct": page.addView(label(R.id.message_list, "SEGREDO conversa")); break;
            case "story": page.addView(label(R.id.reel_viewer_root, "SEGREDO story")); break;
            case "reel": page.addView(pager()); break;
            case "feedreel":
                sized(page, R.id.clips_video_container, 1f, 0.6f);
                tabs(page, R.id.feed_tab);
                break;
            case "home": bar(page, 0); break;
            case "homeshelf": shelf(page); bar(page, 0); break;
            case "videoshelf": sized(page, R.id.watch_player, 1f, 0.25f); shelf(page); break;
            case "shorts": sized(page, R.id.reel_recycler, 1f, 0.85f); break;
            case "search": page.addView(label(R.id.search_query, "SEGREDO busca")); break;
            case "video": page.addView(label(R.id.watch_player, "SEGREDO video")); break;
            case "site": page.addView(label(R.id.url_bar, getIntent().getStringExtra("address"))); break;
            default: page.addView(label(R.id.something_new, "novo"));
        }
        setContentView(page);
    }

    /** Stories that scroll sideways and open, then posts, like a real feed. */
    private void longFeed(LinearLayout page, int storiesId, int first) {
        page.addView(feedList(storiesId, first), new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        tabs(page, R.id.feed_tab);
        page.setFitsSystemWindows(true);
    }

    /** Like the real app: the tabs float over the posts and hide when the feed goes down. */
    private void floatingFeed() {
        android.widget.FrameLayout page = new android.widget.FrameLayout(this);
        page.setKeepScreenOn(true);
        ListView list = feedList(R.id.reels_tray_container, 0);
        list.setPadding(0, 230, 0, 0);
        page.addView(list);
        LinearLayout bar = new LinearLayout(this);
        tabs(bar, R.id.feed_tab);
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setColor(0xff333355);
        pill.setCornerRadius(70);
        bar.setBackground(pill);
        bar.setGravity(Gravity.CENTER);
        android.widget.FrameLayout.LayoutParams place = new android.widget.FrameLayout.LayoutParams(990, 140, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        place.bottomMargin = 42;
        page.addView(bar, place);
        list.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override public void onScrollStateChanged(android.widget.AbsListView view, int state) {}
            @Override public void onScroll(android.widget.AbsListView view, int first, int visible, int total) {
                bar.setVisibility(first == 0 ? View.VISIBLE : View.GONE);
            }
        });
        setContentView(page);
    }

    private ListView feedList(int storiesId, int first) {
        int height = getWindowManager().getCurrentWindowMetrics().getBounds().height();
        ListView list = new ListView(this);
        list.setAdapter(new android.widget.BaseAdapter() {
            @Override public int getCount() { return 40; }
            @Override public Object getItem(int position) { return position; }
            @Override public long getItemId(int position) { return position; }
            @Override public int getViewTypeCount() { return 2; }
            @Override public int getItemViewType(int position) { return position == 0 ? 0 : 1; }
            @Override public View getView(int position, View old, android.view.ViewGroup parent) {
                if (position > 0) {
                    TextView post = label(View.NO_ID, "SEGREDO post " + position);
                    post.setMinHeight(height / 2);
                    return post;
                }
                LinearLayout row = new LinearLayout(FakeActivity.this);
                for (int i = 1; i <= 12; i++) {
                    TextView story = label(View.NO_ID, "story " + i);
                    story.setHeight(height / 8);
                    story.setOnClickListener(v -> show("story"));
                    row.addView(story);
                }
                android.widget.HorizontalScrollView stories = new android.widget.HorizontalScrollView(FakeActivity.this);
                stories.setId(storiesId);
                stories.addView(row);
                return stories;
            }
        });
        list.setSelection(first);
        return list;
    }

    private void sized(LinearLayout page, int id, float width, float height) {
        android.graphics.Rect window = getWindowManager().getCurrentWindowMetrics().getBounds();
        page.addView(label(id, "SEGREDO"), new LinearLayout.LayoutParams((int) (window.width() * width), (int) (window.height() * height)));
    }

    /** A row of Shorts among other things, with the same names as the player. */
    private void shelf(LinearLayout page) {
        LinearLayout row = new LinearLayout(this);
        row.setId(R.id.reel_recycler);
        sized(row, R.id.reel_progress_bar, 0.45f, 0.35f);
        sized(row, R.id.reel_progress_bar, 0.45f, 0.35f);
        page.addView(row);
    }

    private void tabs(LinearLayout page, int selected) {
        LinearLayout row = new LinearLayout(this);
        for (int id : new int[] {R.id.feed_tab, R.id.clips_tab, R.id.search_tab, R.id.direct_tab, R.id.profile_tab}) {
            TextView tab = label(id, getResources().getResourceEntryName(id));
            tab.setSelected(id == selected);
            if (id == R.id.direct_tab) tab.setOnClickListener(v -> show("direct"));
            row.addView(tab);
        }
        page.addView(row);
    }

    private void bar(LinearLayout page, int selected) {
        TextView search = label(R.id.menu_item_search, "lupa");
        search.setOnClickListener(v -> show("search"));
        page.addView(search);
        LinearLayout bar = new LinearLayout(this);
        bar.setId(R.id.pivot_bar);
        for (int i = 0; i < 4; i++) {
            TextView item = label(View.NO_ID, "item " + i);
            item.setSelected(i == selected);
            bar.addView(item);
        }
        page.addView(bar);
    }

    /** Pages as tall as the window, so one swipe moves to the next Reel. */
    private ListView pager() {
        ListView list = new ListView(this);
        list.setId(R.id.clips_viewer_view_pager);
        int height = getWindowManager().getCurrentWindowMetrics().getBounds().height();
        list.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, new String[] {"a", "b", "c", "d"}) {
            @Override public View getView(int position, View old, android.view.ViewGroup parent) {
                View view = super.getView(position, old, parent);
                view.setMinimumHeight(height);
                return view;
            }
        });
        return list;
    }

    private TextView label(int id, String text) {
        TextView view = new TextView(this);
        view.setId(id);
        view.setText(text);
        view.setPadding(12, 40, 12, 40);
        return view;
    }
}
