package com.m4isper.contactsapp.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.m4isper.contactsapp.domain.model.group.GroupColor
import com.m4isper.contactsapp.domain.model.group.GroupIcon

// Метка группы — пользовательский выбор, а не часть схемы: оттенки фиксированные,
// чтобы не меняться от обоев и динамической темы. Средняя светимость читается на обоих фонах.
private val GroupBlue = Color(0xFF2F6FED)
private val GroupCyan = Color(0xFF00838F)
private val GroupTeal = Color(0xFF00897B)
private val GroupGreen = Color(0xFF2E7D32)
private val GroupLime = Color(0xFF827717)
private val GroupAmber = Color(0xFFB26A00)
private val GroupOrange = Color(0xFFD84315)
private val GroupRed = Color(0xFFC62828)
private val GroupPink = Color(0xFFC2185B)
private val GroupPurple = Color(0xFF6A3AB2)
private val GroupBrown = Color(0xFF6D4C41)
private val GroupGray = Color(0xFF5F6B7A)

private val GroupColors: Map<GroupColor, Color> =
    mapOf(
        GroupColor.BLUE to GroupBlue,
        GroupColor.CYAN to GroupCyan,
        GroupColor.TEAL to GroupTeal,
        GroupColor.GREEN to GroupGreen,
        GroupColor.LIME to GroupLime,
        GroupColor.AMBER to GroupAmber,
        GroupColor.ORANGE to GroupOrange,
        GroupColor.RED to GroupRed,
        GroupColor.PINK to GroupPink,
        GroupColor.PURPLE to GroupPurple,
        GroupColor.BROWN to GroupBrown,
        GroupColor.GRAY to GroupGray,
    )

fun GroupColor.toColor(): Color = GroupColors.getValue(this)

private val GroupIcons: Map<GroupIcon, ImageVector> =
    mapOf(
        GroupIcon.LABEL to Icons.Filled.Label,
        GroupIcon.STAR to Icons.Filled.Star,
        GroupIcon.HEART to Icons.Filled.Favorite,
        GroupIcon.FAMILY to Icons.Filled.Group,
        GroupIcon.HOME to Icons.Filled.Home,
        GroupIcon.WORK to Icons.Filled.Work,
        GroupIcon.SCHOOL to Icons.Filled.School,
        GroupIcon.BANK to Icons.Filled.AccountBalance,
        GroupIcon.SHOPPING to Icons.Filled.ShoppingCart,
        GroupIcon.MEDICAL to Icons.Filled.LocalHospital,
        GroupIcon.SPORT to Icons.Filled.SportsSoccer,
        GroupIcon.FITNESS to Icons.Filled.FitnessCenter,
        GroupIcon.TRAVEL to Icons.Filled.Flight,
        GroupIcon.CAR to Icons.Filled.DirectionsCar,
        GroupIcon.FOOD to Icons.Filled.Restaurant,
        GroupIcon.MUSIC to Icons.Filled.MusicNote,
        GroupIcon.GAME to Icons.Filled.SportsEsports,
        GroupIcon.BOOK to Icons.Filled.Book,
        GroupIcon.GIFT to Icons.Filled.CardGiftcard,
        GroupIcon.CAKE to Icons.Filled.Cake,
        GroupIcon.CALL to Icons.Filled.Call,
        GroupIcon.MESSAGE to Icons.Filled.Chat,
        GroupIcon.MAIL to Icons.Filled.Email,
        GroupIcon.VIDEO to Icons.Filled.Videocam,
        GroupIcon.VOICE to Icons.Filled.Mic,
        GroupIcon.PHOTO to Icons.Filled.PhotoCamera,
        GroupIcon.CALENDAR to Icons.Filled.Event,
        GroupIcon.NOTE to Icons.Filled.Description,
        GroupIcon.PET to Icons.Filled.Pets,
    )

fun GroupIcon.toImageVector(): ImageVector = GroupIcons.getValue(this)
