import re
with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'r') as f:
    content = f.read()

new_grid_func = '''import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items

@Composable
fun FeatureCardGrid(
    isDarkTheme: Boolean,
    features: List<FeatureType>,
    onFeatureClick: (FeatureType) -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = features.groupBy { it.category }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 85.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        grouped.forEach { (category, categoryFeatures) ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = category.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp, start = 4.dp)
                )
            }
            items(categoryFeatures, key = { it.id }) { feature ->
                FeatureGridItem(
                    feature = feature,
                    isDarkTheme = isDarkTheme,
                    onClick = { onFeatureClick(feature) }
                )
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}'''

new_item_func = '''@Composable
fun FeatureGridItem(
    feature: FeatureType,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        label = "CardScale"
    )

    val iconData = getFeatureIcon(feature)
    val gradientColors = getFeatureGradient(feature, isDarkTheme)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(
                listOf(
                    iconData.second.copy(alpha = if (isDarkTheme) 0.3f else 0.2f),
                    Color.Transparent
                )
            ),
            width = 1.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(95.dp)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = iconData.second),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            gradientColors.first.copy(alpha = if (isDarkTheme) 0.15f else 0.1f),
                            Color.Transparent
                        ),
                        radius = 200f
                    )
                )
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = iconData.first,
                contentDescription = feature.title,
                tint = iconData.second,
                modifier = Modifier.size(28.dp).padding(bottom = 6.dp)
            )
            Text(
                text = feature.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                lineHeight = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}'''

# Replace old Grid and Item functions
content = re.sub(r'@Composable\s*fun FeatureCardGrid[\s\S]*?\}\s*\}\s*\}', new_grid_func, content, count=1)
content = re.sub(r'@Composable\s*fun FeatureGridItem[\s\S]*?\}\s*\}\s*\}', new_item_func, content, count=1)

with open('app/src/main/java/com/example/ui/FeatureCardGrid.kt', 'w') as f:
    f.write(content)
