package app.chamcong.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.sharp.Add
import androidx.compose.material.icons.sharp.CheckCircle
import androidx.compose.material.icons.sharp.Close
import androidx.compose.material.icons.sharp.KeyboardArrowDown
import androidx.compose.material.icons.sharp.KeyboardArrowLeft
import androidx.compose.material.icons.sharp.KeyboardArrowRight
import androidx.compose.material.icons.sharp.KeyboardArrowUp
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.material.icons.sharp.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Full function-icon set remade per theme — not a shared Material default.
 */
data class ThemeIconSet(
    val save: ImageVector,
    val addMonth: ImageVector,
    val share: ImageVector,
    val settings: ImageVector,
    val prev: ImageVector,
    val next: ImageVector,
    val close: ImageVector,
    val delete: ImageVector,
    val folder: ImageVector,
    val folderOpen: ImageVector,
    val expandMore: ImageVector,
    val expandLess: ImageVector,
    val scrollUp: ImageVector,
    val scrollDown: ImageVector,
    val pdf: ImageVector,
    val image: ImageVector,
    val location: ImageVector,
    val edit: ImageVector,
    val copy: ImageVector,
    val paste: ImageVector,
    val cut: ImageVector,
    val fillDown: ImageVector,
    val backspace: ImageVector,
)

object ThemeIcons {
    fun of(style: AppUiStyle): ThemeIconSet = when (style) {
        AppUiStyle.DEFAULT -> defaultSet
        AppUiStyle.SHEET -> sheetSet
        AppUiStyle.IOS -> iosSet
        AppUiStyle.ONE_UI -> oneUiSet
        AppUiStyle.HARMONY -> harmonySet
        AppUiStyle.MINIMAL -> minimalSet
    }

    /** Classic ChamCong — outlined Material. */
    private val defaultSet = ThemeIconSet(
        save = Icons.Outlined.CheckCircle,
        addMonth = Icons.Outlined.Add,
        share = Icons.AutoMirrored.Outlined.Send,
        settings = Icons.Outlined.Settings,
        prev = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        next = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        close = Icons.Outlined.Close,
        delete = Icons.Filled.Delete,
        folder = Icons.Outlined.Folder,
        folderOpen = Icons.Outlined.FolderOpen,
        expandMore = Icons.Filled.ExpandMore,
        expandLess = Icons.Filled.ExpandLess,
        scrollUp = Icons.Filled.KeyboardArrowUp,
        scrollDown = Icons.Filled.KeyboardArrowDown,
        pdf = Icons.Outlined.PictureAsPdf,
        image = Icons.Outlined.Image,
        location = Icons.Outlined.MyLocation,
        edit = Icons.Outlined.Edit,
        copy = Icons.Outlined.ContentCopy,
        paste = Icons.Outlined.ContentPaste,
        cut = Icons.Outlined.ContentCut,
        fillDown = Icons.Filled.VerticalAlignBottom,
        backspace = Icons.AutoMirrored.Filled.Backspace,
    )

    /** Warm paper — filled stamps. */
    private val sheetSet = ThemeIconSet(
        save = Icons.Filled.CheckCircle,
        addMonth = Icons.Filled.AddCircle,
        share = Icons.Filled.Share,
        settings = Icons.Filled.Settings,
        prev = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        next = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        close = Icons.Filled.Close,
        delete = Icons.Filled.Delete,
        folder = Icons.Filled.Folder,
        folderOpen = Icons.Filled.FolderOpen,
        expandMore = Icons.Filled.ExpandMore,
        expandLess = Icons.Filled.ExpandLess,
        scrollUp = Icons.Filled.KeyboardArrowUp,
        scrollDown = Icons.Filled.KeyboardArrowDown,
        pdf = Icons.Filled.PictureAsPdf,
        image = Icons.Filled.Image,
        location = Icons.Filled.MyLocation,
        edit = Icons.Filled.Edit,
        copy = Icons.Filled.ContentCopy,
        paste = Icons.Filled.ContentPaste,
        cut = Icons.Filled.ContentCut,
        fillDown = Icons.Filled.VerticalAlignBottom,
        backspace = Icons.AutoMirrored.Filled.Backspace,
    )

    /** iOS — rounded system-like. */
    private val iosSet = ThemeIconSet(
        save = Icons.Rounded.CheckCircle,
        addMonth = Icons.Rounded.Add,
        share = Icons.Rounded.Share,
        settings = Icons.Rounded.Settings,
        prev = Icons.Rounded.KeyboardArrowLeft,
        next = Icons.Rounded.KeyboardArrowRight,
        close = Icons.Rounded.Close,
        delete = Icons.Filled.Delete,
        folder = Icons.Outlined.Folder,
        folderOpen = Icons.Outlined.FolderOpen,
        expandMore = Icons.Filled.ExpandMore,
        expandLess = Icons.Filled.ExpandLess,
        scrollUp = Icons.Rounded.KeyboardArrowUp,
        scrollDown = Icons.Rounded.KeyboardArrowDown,
        pdf = Icons.Outlined.PictureAsPdf,
        image = Icons.Outlined.Image,
        location = Icons.Outlined.MyLocation,
        edit = Icons.Outlined.Edit,
        copy = Icons.Outlined.ContentCopy,
        paste = Icons.Outlined.ContentPaste,
        cut = Icons.Outlined.ContentCut,
        fillDown = Icons.Filled.VerticalAlignBottom,
        backspace = Icons.AutoMirrored.Filled.Backspace,
    )

    /** One UI — soft filled + rounded chevrons. */
    private val oneUiSet = ThemeIconSet(
        save = Icons.Rounded.CheckCircle,
        addMonth = Icons.Filled.AddCircle,
        share = Icons.Rounded.Share,
        settings = Icons.Rounded.Settings,
        prev = Icons.Rounded.KeyboardArrowLeft,
        next = Icons.Rounded.KeyboardArrowRight,
        close = Icons.Rounded.Close,
        delete = Icons.Filled.Delete,
        folder = Icons.Filled.Folder,
        folderOpen = Icons.Filled.FolderOpen,
        expandMore = Icons.Filled.ExpandMore,
        expandLess = Icons.Filled.ExpandLess,
        scrollUp = Icons.Rounded.KeyboardArrowUp,
        scrollDown = Icons.Rounded.KeyboardArrowDown,
        pdf = Icons.Filled.PictureAsPdf,
        image = Icons.Filled.Image,
        location = Icons.Filled.MyLocation,
        edit = Icons.Filled.Edit,
        copy = Icons.Filled.ContentCopy,
        paste = Icons.Filled.ContentPaste,
        cut = Icons.Filled.ContentCut,
        fillDown = Icons.Filled.VerticalAlignBottom,
        backspace = Icons.AutoMirrored.Filled.Backspace,
    )

    /** Harmony — sharp geometry. */
    private val harmonySet = ThemeIconSet(
        save = Icons.Sharp.CheckCircle,
        addMonth = Icons.Sharp.Add,
        share = Icons.Sharp.Share,
        settings = Icons.Sharp.Settings,
        prev = Icons.Sharp.KeyboardArrowLeft,
        next = Icons.Sharp.KeyboardArrowRight,
        close = Icons.Sharp.Close,
        delete = Icons.Filled.Delete,
        folder = Icons.Filled.Folder,
        folderOpen = Icons.Filled.FolderOpen,
        expandMore = Icons.Filled.ExpandMore,
        expandLess = Icons.Filled.ExpandLess,
        scrollUp = Icons.Sharp.KeyboardArrowUp,
        scrollDown = Icons.Sharp.KeyboardArrowDown,
        pdf = Icons.Filled.PictureAsPdf,
        image = Icons.Filled.Image,
        location = Icons.Filled.MyLocation,
        edit = Icons.Filled.Edit,
        copy = Icons.Filled.ContentCopy,
        paste = Icons.Filled.ContentPaste,
        cut = Icons.Filled.ContentCut,
        fillDown = Icons.Filled.VerticalAlignBottom,
        backspace = Icons.AutoMirrored.Filled.Backspace,
    )

    /** Minimal — sparse outlined + check (no circle) where possible. */
    private val minimalSet = ThemeIconSet(
        save = Icons.Filled.Check,
        addMonth = Icons.Outlined.Add,
        share = Icons.AutoMirrored.Outlined.Send,
        settings = Icons.Outlined.Settings,
        prev = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        next = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        close = Icons.Outlined.Close,
        delete = Icons.Filled.Delete,
        folder = Icons.Outlined.Folder,
        folderOpen = Icons.Outlined.FolderOpen,
        expandMore = Icons.Filled.ExpandMore,
        expandLess = Icons.Filled.ExpandLess,
        scrollUp = Icons.Filled.KeyboardArrowUp,
        scrollDown = Icons.Filled.KeyboardArrowDown,
        pdf = Icons.Outlined.PictureAsPdf,
        image = Icons.Outlined.Image,
        location = Icons.Outlined.MyLocation,
        edit = Icons.Outlined.Edit,
        copy = Icons.Outlined.ContentCopy,
        paste = Icons.Outlined.ContentPaste,
        cut = Icons.Outlined.ContentCut,
        fillDown = Icons.Filled.VerticalAlignBottom,
        backspace = Icons.AutoMirrored.Filled.Backspace,
    )
}

@Composable
fun rememberThemeIcons(): ThemeIconSet {
    val style = LocalUiTheme.current.style
    return remember(style) { ThemeIcons.of(style) }
}
