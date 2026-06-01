package com.androidapptemplate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.androidapptemplate.ui.theme.AndroidAppTemplateTheme
import dagger.hilt.android.AndroidEntryPoint
import org.jetbrains.annotations.Async
import kotlin.Int
import kotlin.Unit

/*
* Questions/Clarifications
* - are we supporting multiple feeds?
* - if not,
*   - how should the header respond?
* - What happends when we scroll on the group?
*   - is more content rendered?
*   - or is another group shown?
* */

// data
data class FeedModel(
    val id: Int,
    val title: String,
    val itemModels: List<FeedItemModel>
) {

}

data class FeedItemModel(
    val itemId: Int,
    val topic: String,
    val headline: String,
    val subheadline: String?,
    val imageUrl: String?,
    val dateString: String?
)

val exampleFeedModel1 = FeedModel(
    id = 1,
    title = "Top Stories",
    itemModels = listOf(
        FeedItemModel(
            itemId = 101,
            topic = "Entertainment",
            headline = "Summer movie lineup announced",
            subheadline = "A fresh slate of releases arrives throughout the season",
            imageUrl = "https://picsum.photos/id/1025/800/450",
            dateString = "Today"
        ),
        FeedItemModel(
            itemId = 102,
            topic = "Sports",
            headline = "Championship preview",
            subheadline = "Key matchups and players to watch before the final",
            imageUrl = "https://picsum.photos/id/1062/800/450",
            dateString = "Yesterday"
        ),
        FeedItemModel(
            itemId = 103,
            topic = "Travel",
            headline = "Weekend escapes close to home",
            subheadline = "Short trips for families looking for a quick break",
            imageUrl = "https://picsum.photos/id/1036/800/450",
            dateString = "4 days ago"
        )
    )
)

val exampleFeedModel2 = FeedModel(
    id = 2,
    title = "Editor's Picks",
    itemModels = listOf(
        FeedItemModel(
            itemId = 201,
            topic = "Food",
            headline = "New brunch spots worth trying",
            subheadline = "Local favorites add seasonal menus and patio seating",
            imageUrl = "https://picsum.photos/id/1080/800/450",
            dateString = "Today"
        ),
        FeedItemModel(
            itemId = 202,
            topic = "Technology",
            headline = "Smart home setup guide",
            subheadline = "Simple upgrades that make everyday routines easier",
            imageUrl = "https://picsum.photos/id/180/800/450",
            dateString = "Yesterday"
        ),
        FeedItemModel(
            itemId = 203,
            topic = "Culture",
            headline = "Museum nights return downtown",
            subheadline = "Evening events feature music, exhibits, and family activities",
            imageUrl = "https://picsum.photos/id/1059/800/450",
            dateString = "4 days ago"
        )
    )
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidAppTemplateTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RenderDataModel(
                        feed = exampleFeedModel1,
                        modifier = Modifier.padding(innerPadding),
                        onMoreOptionsClicked = { id -> }
                    )
                }
            }
        }
    }
}

@Composable
fun RenderDataModel(
    feed: FeedModel,
    modifier: Modifier = Modifier,
    onMoreOptionsClicked: (Int) -> Unit,
) {
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = modifier.padding(8.dp),
        state = listState
    ) {
        item {
            Text(feed.title, style = MaterialTheme.typography.titleLarge)
        }
        item {
            PrimaryNewsItem(
                feed.itemModels.first(),
                onMoreOptionsClicked = onMoreOptionsClicked,
            )
        }

        items(
            items = feed.itemModels.drop(0),
            key = { item -> item.itemId }
        ) { item ->
            SecondaryNewsItem(
                item = item,
                onMoreOptionsClicked = onMoreOptionsClicked,
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}

@Composable
fun PrimaryNewsItem(
    item: FeedItemModel,
    onMoreOptionsClicked: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.ic_launcher_foreground),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )
        Column(modifier = Modifier.padding(8.dp)) {
            Text(item.topic, style = MaterialTheme.typography.labelLarge)
            Text(
                item.headline,
            )
            item.subheadline?.let { subheadline ->
                Text(
                    subheadline, overflow = TextOverflow.Ellipsis
                )
            }
            item.dateString?.let { dateString ->
                Text(dateString, style = MaterialTheme.typography.bodySmall)
            }

        }
    }

}

@Composable
fun SecondaryNewsItem(
    item: FeedItemModel,
    onMoreOptionsClicked: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            placeholder = painterResource(R.drawable.ic_launcher_foreground),
            modifier = Modifier
                .size(128.dp)
                .padding(4.dp)
        )
        Column() {
            Text(item.topic, style = MaterialTheme.typography.labelLarge)
            Text(item.headline, overflow = TextOverflow.Ellipsis)
            item.subheadline?.let { subheadline ->
                Text(subheadline, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                item.dateString?.let { dateString ->
                    Text(dateString, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    onMoreOptionsClicked(item.itemId)
                }) {
                            Icon( imageVector = Icons.Filled.MoreVert, contentDescription = "More Options")
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun NewsItemPReview() {
    AndroidAppTemplateTheme {
        RenderDataModel(exampleFeedModel1, onMoreOptionsClicked = {})
    }
}

/*
* Thoughts
* If we are supporting multiple feeds, then it doesn't make sense to make news Item Preview a Lazy Column
* It should be a fixed column. Maybe with a button to take you to a new page?
*
* IF, the group is supposed to show more items, then a lazy column makes sense
* */