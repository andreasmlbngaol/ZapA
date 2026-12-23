package id.andreasmlbngaol.zap_a.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EngineConfig(
    val demo: Boolean = false,
    val startHidden: Boolean = false,
    val target: String? = null,
    val invite: String? = null,
    val verbose: Boolean = false,
    val demoPage: String? = null,
    val dataRoot: String? = null,
)

@Serializable
data class CommandResult(
    val ok: Boolean = false,
    val revision: Long = 0,
    val error: String? = null,
)

@Serializable
data class ZapSnapshot(
    val revision: Long = 0,
    val demo: Boolean = false,
    val linked: Boolean = false,
    val linkStatus: LinkStatusDto = LinkStatusDto.Starting,
    val appLocked: Boolean = false,
    val appLockHasPassword: Boolean = false,
    val appLockWrong: Boolean = false,
    val windowHidden: Boolean = false,
    val wantsShow: Boolean = false,
    val wantsFocus: Boolean = false,
    val wantsQuit: Boolean = false,
    val sidebarVisible: Boolean = true,
    val page: String = "chats",
    val activeAccountId: String = "1",
    val addingAccount: Boolean = false,
    val accounts: List<AccountSummaryDto> = emptyList(),
    val me: String? = null,
    val meName: String? = null,
    val meAbout: String? = null,
    val meAvatar: String? = null,
    val syncing: Boolean = false,
    val syncPercent: Int? = null,
    val chats: List<ChatDto> = emptyList(),
    val search: String = "",
    val searchHits: List<SearchHitDto> = emptyList(),
    val chatFilter: String = "all",
    val labelFilter: String? = null,
    val labels: List<LabelDto> = emptyList(),
    val showArchived: Boolean = false,
    val showStarred: Boolean = false,
    val showAllUnread: Boolean = false,
    val lockedFolderOpen: Boolean = false,
    val hasLockedChats: Boolean = false,
    val hasChatLockCode: Boolean = false,
    val chatLockError: Boolean = false,
    val unreadChatsTotal: Int = 0,
    val archivedCount: Int = 0,
    val openChat: OpenChatDto? = null,
    val infoPanel: InfoPanelDto? = null,
    val calls: List<CallLogEntryDto> = emptyList(),
    val callFilter: String = "all",
    val activeCall: ActiveCallDto? = null,
    val statusGroups: List<StatusGroupDto> = emptyList(),
    val statusViewerSender: String? = null,
    val statusViewerIndex: Int = 0,
    val statusComposing: Boolean = false,
    val statusImagePath: String? = null,
    val communities: List<CommunityDto> = emptyList(),
    val selectedCommunity: String? = null,
    val communitiesLoading: Boolean = false,
    val starred: List<StarredDto> = emptyList(),
    val allUnread: List<UnreadRowDto> = emptyList(),
    val picker: PickerDto? = null,
    val voicePlayer: VoicePlayerDto? = null,
    val recording: RecordingDto? = null,
    val videoPlayer: VideoPlayerDto? = null,
    val imagePreview: ImagePreviewDto? = null,
    val stickerPreview: String? = null,
    val dialog: DialogDto? = null,
    val toasts: List<ToastDto> = emptyList(),
    val newChatContacts: List<ContactDto> = emptyList(),
    val blocklist: List<ContactDto> = emptyList(),
    val messageReceipts: MessageReceiptsDto? = null,
    val settings: SettingsDto = SettingsDto(),
    val error: String? = null,
)

@Serializable
sealed interface LinkStatusDto {
    @Serializable
    @SerialName("starting")
    data object Starting : LinkStatusDto

    @Serializable
    @SerialName("unlinked")
    data class Unlinked(
        val qrWidth: Int = 0,
        val qrBits: String? = null,
        val pairCode: String? = null,
        val pairingPhone: String? = null,
    ) : LinkStatusDto

    @Serializable
    @SerialName("connecting")
    data object Connecting : LinkStatusDto

    @Serializable
    @SerialName("connected")
    data object Connected : LinkStatusDto

    @Serializable
    @SerialName("disconnected")
    data class Disconnected(val reason: String = "") : LinkStatusDto

    @Serializable
    @SerialName("loggedOut")
    data object LoggedOut : LinkStatusDto

    @Serializable
    @SerialName("failed")
    data class Failed(val reason: String = "") : LinkStatusDto
}

@Serializable
data class AccountSummaryDto(
    val id: String,
    val label: String,
    val phone: String? = null,
    val avatar: String? = null,
    val unreadChats: Int = 0,
    val notifications: Boolean = true,
    val linked: Boolean = false,
    val active: Boolean = false,
)

@Serializable
data class ChatDto(
    val id: String,
    val name: String,
    val kind: String = "direct",
    val avatar: String? = null,
    val lastActivity: Long = 0,
    val unread: Int = 0,
    val markedUnread: Boolean = false,
    val archived: Boolean = false,
    val pinned: Boolean = false,
    val muted: Boolean = false,
    val locked: Boolean = false,
    val favorite: Boolean = false,
    val left: Boolean = false,
    val readOnly: Boolean = false,
    val unreadMention: Boolean = false,
    val labels: List<String> = emptyList(),
    val typing: String? = null,
    val draft: String? = null,
    val last: LastMessageDto? = null,
)

@Serializable
data class LastMessageDto(
    val fromMe: Boolean = false,
    val senderName: String? = null,
    val summary: String = "",
    val status: String = "none",
)

@Serializable
data class LabelDto(
    val id: String,
    val name: String,
    val colorHex: String = "#1D6A54",
)

@Serializable
data class TypingDto(
    val name: String,
    val recording: Boolean = false,
)

@Serializable
data class PresenceDto(
    val online: Boolean = false,
    val lastSeen: Long? = null,
)

@Serializable
data class PinDto(
    val messageId: String,
    val summary: String = "",
)

@Serializable
data class ReplyDraftDto(
    val id: String,
    val chat: String? = null,
    val senderName: String = "",
    val summary: String = "",
)

@Serializable
data class PendingDto(
    val index: Int = 0,
    val id: Long = 0,
    val name: String = "",
    val isImage: Boolean = false,
    val path: String? = null,
)

@Serializable
data class UploadDto(
    val id: Long = 0,
    val name: String = "",
    val percent: Int = 0,
    val secondsLeft: Int? = null,
)

@Serializable
data class MarkupSpanDto(
    val text: String = "",
    val bold: Boolean = false,
    val italic: Boolean = false,
    val strike: Boolean = false,
    val mono: Boolean = false,
    val link: String? = null,
    val mention: Boolean = false,
    val quote: Boolean = false,
)

@Serializable
data class OpenChatDto(
    val chat: ChatDto,
    val messages: List<MessageDto> = emptyList(),
    val canSend: Boolean = true,
    val canCall: Boolean = true,
    val canEditInfo: Boolean = false,
    val canAddMembers: Boolean = false,
    val canManageGroup: Boolean = false,
    val canShareInviteLink: Boolean = false,
    val canMentionEveryone: Boolean = false,
    val blocked: Boolean = false,
    val groupMembers: List<ContactDto> = emptyList(),
    val typing: List<TypingDto> = emptyList(),
    val presence: PresenceDto? = null,
    val pins: List<PinDto> = emptyList(),
    val composer: String = "",
    val replyTo: ReplyDraftDto? = null,
    val editingId: String? = null,
    val pending: List<PendingDto> = emptyList(),
    val pendingViewOnce: Boolean = false,
    val uploads: List<UploadDto> = emptyList(),
    val composerPreview: LinkPreviewDto? = null,
    val emojiSuggestions: List<EmojiSuggestionDto> = emptyList(),
    val selection: List<String> = emptyList(),
    val chatSearchOpen: Boolean = false,
    val chatSearchQuery: String = "",
    val chatSearchPending: Boolean = false,
    val chatSearchHits: List<MessageDto> = emptyList(),
    val loadingOlder: Boolean = false,
    val historyComplete: Boolean = false,
    val unreadDividerCount: Int? = null,
    val jumpToMessageId: String? = null,
    val scrollToBottom: Boolean = false,
)

@Serializable
data class MessageDto(
    val id: String,
    val chat: String,
    val sender: String,
    val senderName: String = "",
    val fromMe: Boolean = false,
    val timestamp: Long = 0,
    val kind: String = "text",
    val status: String = "none",
    val text: String? = null,
    val caption: String? = null,
    val summary: String = "",
    val spans: List<MarkupSpanDto> = emptyList(),
    val quoted: QuotedDto? = null,
    val reactions: List<ReactionDto> = emptyList(),
    val edited: Boolean = false,
    val forwarded: Boolean = false,
    val starred: Boolean = false,
    val pinned: Boolean = false,
    val isLocal: Boolean = false,
    val canEdit: Boolean = false,
    val canDeleteForEveryone: Boolean = false,
    val canPrivateReply: Boolean = false,
    val showSenderName: Boolean = false,
    val media: MediaDto? = null,
    val thumbnailB64: String? = null,
    val seconds: Int? = null,
    val waveform: List<Int> = emptyList(),
    val fileName: String? = null,
    val pages: Int? = null,
    val animated: Boolean = false,
    val hasMotion: Boolean = false,
    val stickerPackName: String? = null,
    val stickerPackCount: Int? = null,
    val location: LocationDto? = null,
    val contact: ContactCardDto? = null,
    val poll: PollDto? = null,
    val interactive: InteractiveCardDto? = null,
    val linkPreview: LinkPreviewDto? = null,
    val disappearingSeconds: Int? = null,
    val callInfo: CallEntryDto? = null,
    val onceKind: String? = null,
    val unsupportedWhat: String? = null,
    val singleEmoji: Boolean = false,
)

@Serializable
data class MediaDto(
    val mime: String = "",
    val size: Long = 0,
    val width: Int? = null,
    val height: Int? = null,
    val path: String? = null,
    val state: String = "idle",
    val error: String? = null,
    val progress: Int? = null,
)

@Serializable
data class QuotedDto(
    val id: String,
    val senderName: String = "",
    val summary: String = "",
)

@Serializable
data class ReactionDto(
    val emoji: String,
    val fromMe: Boolean = false,
    val senderName: String = "",
)

@Serializable
data class LinkPreviewDto(
    val url: String,
    val title: String? = null,
    val description: String? = null,
)

@Serializable
data class LocationDto(
    val latitude: Double,
    val longitude: Double,
    val name: String? = null,
    val address: String? = null,
    val live: Boolean = false,
    val ended: Boolean = false,
)

@Serializable
data class ContactCardDto(
    val displayName: String,
    val vcard: String = "",
)

@Serializable
data class PollDto(
    val question: String,
    val options: List<String> = emptyList(),
    val selectable: Int = 1,
    val counts: List<Int> = emptyList(),
    val selected: List<Int> = emptyList(),
    val voters: Int = 0,
    val canVote: Boolean = true,
    val refreshing: Boolean = false,
    val hideVoterNames: Boolean = false,
    val votes: List<PollVoterDto> = emptyList(),
)

@Serializable
data class PollVoterDto(
    val name: String,
    val fromMe: Boolean = false,
    val timestamp: Long = 0,
    val choices: List<Int> = emptyList(),
)

@Serializable
data class InteractiveCardDto(
    val body: String = "",
    val needsPhone: Boolean = false,
    val image: MediaDto? = null,
    val buttons: List<InteractiveButtonDto> = emptyList(),
)

@Serializable
data class InteractiveButtonDto(
    val index: Int = 0,
    val label: String = "",
    val url: String? = null,
    val actionKind: String = "unavailable",
    val copyCode: String? = null,
    val options: List<InteractiveOptionDto> = emptyList(),
)

@Serializable
data class InteractiveOptionDto(
    val index: Int = 0,
    val section: String = "",
    val title: String = "",
    val description: String = "",
)

@Serializable
data class CallEntryDto(
    val video: Boolean = false,
    val status: String = "answered",
    val duration: Long = 0,
    val group: Boolean = false,
    val participants: Int? = null,
)

@Serializable
data class ContactDto(
    val id: String,
    val name: String,
    val phone: String? = null,
    val avatar: String? = null,
    val isAdmin: Boolean = false,
    val isCreator: Boolean = false,
)

@Serializable
data class InfoPanelDto(
    val chat: ChatDto,
    val view: String = "overview",
    val description: String? = null,
    val disappearingSeconds: Int = 0,
    val infoLocked: Boolean? = null,
    val groupSettings: GroupSettingsDto? = null,
    val canEditInfo: Boolean = false,
    val canAddMembers: Boolean = false,
    val canManageGroup: Boolean = false,
    val canShareInviteLink: Boolean = false,
    val members: List<ContactDto> = emptyList(),
    val inviteLink: InviteLinkDto? = null,
    val mediaPending: Boolean = false,
    val mediaItems: List<MediaItemDto> = emptyList(),
    val docItems: List<MediaItemDto> = emptyList(),
    val linkItems: List<InfoLinkDto> = emptyList(),
)

@Serializable
data class GroupSettingsDto(
    val announce: Boolean = false,
    val membersAdd: Boolean = false,
    val approval: Boolean = false,
    val membersShareLink: Boolean = false,
)

@Serializable
data class InviteLinkDto(
    val state: String = "loading",
    val url: String? = null,
)

@Serializable
data class MediaItemDto(
    val messageId: String,
    val timestamp: Long = 0,
    val path: String? = null,
    val label: String = "",
    val isVideo: Boolean = false,
)

@Serializable
data class InfoLinkDto(
    val messageId: String,
    val timestamp: Long = 0,
    val url: String,
    val title: String? = null,
)

@Serializable
data class CallLogEntryDto(
    val messageId: String,
    val chat: String,
    val name: String,
    val avatar: String? = null,
    val fromMe: Boolean = false,
    val video: Boolean = false,
    val status: String = "answered",
    val duration: Long = 0,
    val timestamp: Long = 0,
    val group: Boolean = false,
    val participants: Int? = null,
)

@Serializable
data class ActiveCallDto(
    val generation: Long = 0,
    val chat: String = "",
    val title: String = "",
    val avatar: String? = null,
    val incoming: Boolean = false,
    val video: Boolean = false,
    val phase: String = "placing",
    val durationSecs: Long = 0,
    val muted: Boolean = false,
    val speakerMuted: Boolean = false,
    val cameraOn: Boolean = false,
    val remoteVideo: Boolean = false,
    val surfaceHidden: Boolean = false,
    val outcome: String? = null,
    val participants: List<CallParticipantDto> = emptyList(),
    val microphone: String? = null,
    val speaker: String? = null,
    val camera: String? = null,
    val hasLocalFrame: Boolean = false,
    val localFrameSeq: Long = 0,
    val hasRemoteFrame: Boolean = false,
    val remoteFrameSeq: Long = 0,
)

@Serializable
data class CallParticipantDto(
    val id: String,
    val name: String,
    val joined: Boolean = false,
    val video: Boolean = false,
    val avatar: String? = null,
)

@Serializable
data class StatusGroupDto(
    val sender: String,
    val name: String,
    val avatar: String? = null,
    val fromMe: Boolean = false,
    val allViewed: Boolean = false,
    val items: List<StatusItemDto> = emptyList(),
)

@Serializable
data class StatusItemDto(
    val id: String,
    val sender: String,
    val timestamp: Long = 0,
    val fromMe: Boolean = false,
    val text: String? = null,
    val mediaPath: String? = null,
    val isVideo: Boolean = false,
    val background: Long? = null,
    val viewed: Boolean = false,
    val downloadFailed: Boolean = false,
)

@Serializable
data class CommunityDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val subgroups: List<CommunitySubgroupDto> = emptyList(),
)

@Serializable
data class CommunitySubgroupDto(
    val id: String,
    val name: String,
    val isAnnouncements: Boolean = false,
    val memberCount: Int? = null,
    val joined: Boolean = false,
    val joining: Boolean = false,
)

@Serializable
data class StarredDto(
    val chat: String,
    val chatName: String,
    val messageId: String,
    val senderName: String,
    val summary: String,
    val timestamp: Long = 0,
)

@Serializable
data class UnreadRowDto(
    val accountId: String,
    val chat: String,
    val name: String,
    val unread: Int = 0,
    val muted: Boolean = false,
    val mention: Boolean = false,
)

@Serializable
data class EmojiGroupDto(
    val id: String,
    val label: String,
    val icon: String,
    val emojis: List<String> = emptyList(),
)

@Serializable
data class EmojiSuggestionDto(
    val emoji: String,
    val shortcode: String,
    val name: String,
)

@Serializable
data class PickerDto(
    val tab: String = "emoji",
    val search: String = "",
    val recentEmoji: List<String> = emptyList(),
    val emojiItems: List<String> = emptyList(),
    val emojiGroups: List<EmojiGroupDto> = emptyList(),
    val gifs: List<GifDto> = emptyList(),
    val gifPending: Boolean = false,
    val gifError: String? = null,
    val stickerShelf: String = "recent",
    val stickers: List<String> = emptyList(),
    val stickerPacks: List<StickerPackDto> = emptyList(),
)

@Serializable
data class GifDto(
    val id: String,
    val still: String? = null,
    val animated: String? = null,
    val mp4: String = "",
    val width: Int = 0,
    val height: Int = 0,
)

@Serializable
data class StickerPackDto(
    val name: String,
    val dir: String,
    val count: Int = 0,
    val local: Boolean = false,
)

@Serializable
data class VoicePlayerDto(
    val messageId: String,
    val playing: Boolean = false,
    val loading: Boolean = false,
    val positionSecs: Float = 0f,
    val totalSecs: Float = 0f,
    val speed: Float = 1f,
)

@Serializable
data class RecordingDto(
    val elapsedSecs: Float = 0f,
    val listening: Boolean = false,
    val levels: List<Float> = emptyList(),
    val error: String? = null,
)

@Serializable
data class VideoPlayerDto(
    val messageId: String,
    val path: String = "",
    val playing: Boolean = false,
    val loading: Boolean = false,
    val positionSecs: Float = 0f,
    val totalSecs: Float = 0f,
    val muted: Boolean = false,
    val speed: Float = 1f,
    val width: Int = 0,
    val height: Int = 0,
    val frameSeq: Long = 0,
)

@Serializable
data class ImagePreviewDto(
    val path: String = "",
    val messageId: String = "",
    val chat: String = "",
    val hasPrev: Boolean = false,
    val hasNext: Boolean = false,
)

@Serializable
data class DialogDto(
    val kind: String = "",
    val chat: String? = null,
    val message: String? = null,
    val messages: List<String> = emptyList(),
    val forEveryone: Boolean? = null,
    val includeMedia: Boolean? = null,
    val blocked: Boolean? = null,
    val button: Int? = null,
    val member: String? = null,
    val token: String? = null,
    val video: Boolean? = null,
    val forwardRecipients: List<String> = emptyList(),
    val forwardReviewing: Boolean = false,
    val forwardLimit: Int = 5,
    val newGroup: NewGroupDraftDto? = null,
)

@Serializable
data class NewGroupDraftDto(
    val step: String = "members",
    val name: String = "",
    val selected: List<String> = emptyList(),
    val creating: Boolean = false,
)

@Serializable
data class ToastDto(
    val index: Int = 0,
    val message: String = "",
    val isError: Boolean = false,
)

@Serializable
data class SearchHitDto(
    val chat: String,
    val chatName: String,
    val messageId: String,
    val snippet: String,
    val timestamp: Long = 0,
)

@Serializable
data class MessageReceiptsDto(
    val chat: String,
    val messageId: String,
    val recipients: List<RecipientDto> = emptyList(),
)

@Serializable
data class RecipientDto(
    val id: String,
    val name: String,
    val deliveredAt: Long? = null,
    val readAt: Long? = null,
    val playedAt: Long? = null,
)

@Serializable
data class DeviceDto(
    val id: String,
    val label: String,
)

@Serializable
data class StorageStatsDto(
    val filesTotal: Long = 0,
    val bytesTotal: Long = 0,
    val imageBytes: Long = 0,
    val videoBytes: Long = 0,
    val stickerBytes: Long = 0,
    val otherBytes: Long = 0,
)

@Serializable
data class SettingsDto(
    val theme: String = "system",
    val customTitlebar: Boolean = true,
    val enterSends: Boolean = true,
    val sendReadReceipts: Boolean = true,
    val sendTyping: Boolean = true,
    val autoDownload: Boolean = true,
    val historyPrefetch: Boolean = false,
    val showWallpaper: Boolean = true,
    val keepRunningInBackground: Boolean = true,
    val notifications: Boolean = true,
    val notificationContent: Boolean = true,
    val notificationLimit: String = "off",
    val startWithSystem: Boolean? = null,
    val autoLock: String = "fifteenMinutes",
    val appLockConfigured: Boolean = false,
    val downloadFolder: String? = null,
    val keepChatsArchived: Boolean = true,
    val proxy: String = "",
    val giphyKey: String = "",
    val preferredMic: String? = null,
    val preferredSpeaker: String? = null,
    val preferredCamera: String? = null,
    val microphones: List<DeviceDto> = emptyList(),
    val speakers: List<DeviceDto> = emptyList(),
    val cameras: List<DeviceDto> = emptyList(),
    val storageStats: StorageStatsDto? = null,
    val version: String = "0.22.1",
    val updateAvailable: String? = null,
    val linkPreviewsDisabled: Boolean = false,
)
