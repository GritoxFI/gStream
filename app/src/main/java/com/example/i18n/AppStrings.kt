package com.example.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.AppLanguage

@Immutable
interface AppStrings {
    val appName: String get() = "gStream"
    val unofficialTag: String

    // Navigation
    val navHome: String
    val navFavorites: String
    val navHistory: String
    val navSettings: String

    // Home
    val homeGreeting: String
    val homeSubtitle: String
    val searchChannelHint: String
    val openStream: String
    val addToMultistream: String
    val openChatOnly: String
    val continueWatching: String
    val liveNow: String get() = "LIVE"
    val offline: String get() = "OFFLINE"
    val viewersLabel: String
    val quickBookmarks: String
    val favoritesEmptyTitle: String
    val favoritesEmptyBody: String
    val historyEmptyTitle: String
    val historyEmptyBody: String
    val bookmarksEmptyBody: String
    val activeSessionsBanner: String
    val returnToPlayer: String
    val refreshAll: String
    val popularStartersTitle: String

    // Player & Multistream
    val modeVideo: String
    val modeAudio: String
    val modeChatOnly: String
    val rotateLandscape: String
    val rotatePortrait: String
    val pipMode: String get() = "PiP"
    val sleepTimer: String
    val sleepTimerOff: String
    val bookmarkSaved: String
    val addBookmarkTitle: String
    val bookmarkNoteHint: String
    val save: String
    val cancel: String
    val closeTab: String
    val addTab: String
    val maxTabsReached: String
    val showTabs: String
    val showChat: String
    val hideChat: String
    val audioOnlyHeadline: String
    val chatOnlyHeadline: String
    val liveBadge: String get() = "LIVE"
    val reconnecting: String
    val connecting: String
    val channelOfflineNote: String
    val retry: String
    val sleepRemaining: String
    val backToLive: String
    val unreadBgDivider: String
    val jumpToMention: String
    val minutesShort: String get() = "min"

    // Chat
    val chatPlaceholder: String
    val chatSignInPrompt: String
    val chatSignInButton: String
    val chatSearchHint: String
    val chatFilterAll: String
    val chatFilterMentions: String
    val chatFilterDeleted: String
    val chatFilterBackground: String
    val chatNoMatches: String
    val chatEmptyWaiting: String
    val modDeletedTag: String
    val modTimeoutTag: String
    val modBanTag: String
    val mentionBadge: String
    val actionCopy: String
    val actionReply: String
    val actionAddHighlight: String
    val actionAddBlocked: String
    val actionBookmarkMsg: String
    val copiedToast: String
    val addedHighlightToast: String
    val addedBlockedToast: String
    val sendFailedNoClientId: String
    val sendFailedError: String

    // History tabs
    val tabHistory: String
    val tabBookmarks: String
    val delete: String

    // Settings Header, Groups & Categories
    val settingsTitle: String
    val settingsGroupCore: String
    val settingsGroupExperience: String
    val settingsGroupSystem: String

    val catGeneral: String; val catGeneralSub: String
    val catPlayback: String; val catPlaybackSub: String
    val catChat: String; val catChatSub: String
    val catAppearance: String; val catAppearanceSub: String
    val catAlerts: String; val catAlertsSub: String
    val catMultistream: String; val catMultistreamSub: String
    val catPerformance: String; val catPerformanceSub: String
    val catAccount: String; val catAccountSub: String
    val catConnection: String; val catConnectionSub: String

    // Settings Subgroups
    val subPlaybackMain: String
    val subDisplayGestures: String
    val subChatBehavior: String
    val subChatContent: String
    val subChatDeletedFilter: String
    val subAppearanceText: String
    val subAppearanceMarkers: String
    val subAppearanceLayout: String
    val subAlertsMatching: String
    val subAlertsDelivery: String
    val subPerfHistory: String
    val subPerfVideo: String
    val subPerfCache: String
    val subAccountKick: String
    val subAccountData: String
    val subAccountBackup: String
    val subConnReconnect: String
    val subConnDiagnostics: String

    // General & Language
    val setLangName: String; val setLangDesc: String
    val setStartTabName: String; val setStartTabDesc: String
    val setConfirmExitName: String; val setConfirmExitDesc: String

    // Playback & Display
    val setDefaultOrientName: String; val setDefaultOrientDesc: String
    val setAutoRotateName: String; val setAutoRotateDesc: String
    val setDefaultModeName: String; val setDefaultModeDesc: String
    val setBgActionName: String; val setBgActionDesc: String
    val setDefaultQualityName: String; val setDefaultQualityDesc: String
    val setAutoPlayName: String; val setAutoPlayDesc: String
    val setKeepScreenName: String; val setKeepScreenDesc: String
    val setSleepDefaultName: String; val setSleepDefaultDesc: String
    val setSwipeGesturesName: String; val setSwipeGesturesDesc: String
    val bgPip: String get() = "Picture-in-Picture"
    val bgAudio: String; val bgStop: String

    // Chat
    val setTimestampsName: String; val setTimestampsDesc: String
    val set24hName: String; val set24hDesc: String
    val setAutoScrollName: String; val setAutoScrollDesc: String
    val setBgDividerName: String; val setBgDividerDesc: String
    val setMaxSuggestionsName: String; val setMaxSuggestionsDesc: String
    val setShowEmotesName: String; val setShowEmotesDesc: String
    val setShowModEventsName: String; val setShowModEventsDesc: String
    val setShowSystemName: String; val setShowSystemDesc: String
    val setKeepDeletedName: String; val setKeepDeletedDesc: String
    val setBlockedWordsName: String; val setBlockedWordsDesc: String
    val addWordHint: String

    // Appearance
    val setFontSizeName: String; val setFontSizeDesc: String
    val setDensityName: String; val setDensityDesc: String
    val setAltRowsName: String; val setAltRowsDesc: String
    val setUserColorsName: String; val setUserColorsDesc: String
    val setBadgesName: String; val setBadgesDesc: String
    val setDeletedStyleName: String; val setDeletedStyleDesc: String
    val setChatWidthName: String; val setChatWidthDesc: String
    val setChatSideName: String; val setChatSideDesc: String
    val sideRight: String; val sideLeft: String
    val densityCompact: String; val densityNormal: String; val densityRelaxed: String
    val styleMutedTag: String; val styleBorder: String; val styleNone: String

    // Alerts & Highlights
    val setNicknameName: String; val setNicknameDesc: String
    val setKeywordsName: String; val setKeywordsDesc: String
    val setCaseSensitiveLabel: String; val setCaseSensitiveDesc: String
    val setWholeWordLabel: String; val setWholeWordDesc: String
    val setHighlightColorName: String; val setHighlightColorDesc: String
    val colorKickGreen: String; val colorAmber: String; val colorCyan: String; val colorPurple: String
    val setMentionSoundName: String; val setMentionSoundDesc: String
    val setMentionVibrateName: String; val setMentionVibrateDesc: String
    val setMentionBgNotifName: String; val setMentionBgNotifDesc: String

    // Multistream
    val setTabAutoHideName: String; val setTabAutoHideDesc: String
    val setSwipeTabsName: String; val setSwipeTabsDesc: String
    val setKeepBgChatsName: String; val setKeepBgChatsDesc: String
    val setTabBadgesName: String; val setTabBadgesDesc: String
    val setMaxTabsName: String; val setMaxTabsDesc: String
    val alwaysVisible: String

    // Performance & Memory
    val setMaxMessagesName: String; val setMaxMessagesDesc: String
    val setRetentionName: String; val setRetentionDesc: String
    val setProtectImpName: String; val setProtectImpDesc: String
    val setBatchName: String; val setBatchDesc: String
    val setHwDecodeName: String; val setHwDecodeDesc: String
    val setHlsBufferName: String; val setHlsBufferDesc: String
    val setAnimEmotesName: String; val setAnimEmotesDesc: String
    val setBatterySaverName: String; val setBatterySaverDesc: String
    val setCacheSizeName: String; val setCacheSizeDesc: String
    val clearCacheBtn: String
    val cacheClearedToast: String
    val retSession: String
    val ret1h: String get() = "1 h"
    val ret6h: String get() = "6 h"
    val ret24h: String; val ret7d: String; val retForever: String
    val bufLow: String; val bufBalanced: String; val bufStable: String
    val batchRealtime: String

    // Account & Privacy
    val setKickAccountName: String; val setKickAccountDescConnected: String; val setKickAccountDescDisconnected: String
    val signInKick: String; val signOutKick: String
    val setSaveHistoryName: String; val setSaveHistoryDesc: String
    val clearHistoryBtn: String; val clearBookmarksBtn: String; val clearFavoritesBtn: String
    val backupExportBtn: String; val backupImportBtn: String
    val dataClearedToast: String; val backupDoneToast: String

    // Connection & Diagnostics
    val setAutoReconnectName: String; val setAutoReconnectDesc: String
    val setReconnectDelayName: String; val setReconnectDelayDesc: String
    val setDiagLogName: String; val setDiagLogDesc: String
    val setApiStatusName: String; val apiConfigured: String; val apiNotConfigured: String
    val setAboutName: String; val setAboutDesc: String

    // Dialog / Notifications
    val exitConfirmTitle: String
    val exitConfirmBody: String
    val exitConfirmYes: String
    val notifBackgroundPlaying: String
    val notifMentionTitle: String
}

object FinnishStrings : AppStrings {
    override val unofficialTag = "Kick.com-katselu & chat"
    override val navHome = "Koti"
    override val navFavorites = "Suosikit"
    override val navHistory = "Historia"
    override val navSettings = "Asetukset"

    override val homeGreeting = "Suorat lähetykset"
    override val homeSubtitle = "OLED-katselu, taustaääni ja pysyvä live-chat"
    override val searchChannelHint = "Kanavan nimi (esim. xqc, trainwreckstv)..."
    override val openStream = "Avaa"
    override val addToMultistream = "Lisää välilehteen"
    override val openChatOnly = "Pelkkä chat"
    override val continueWatching = "Jatka katselua"
    override val viewersLabel = "katsojaa"
    override val quickBookmarks = "Viimeisimmät kirjanmerkit"
    override val favoritesEmptyTitle = "Ei vielä suosikkikanavia"
    override val favoritesEmptyBody = "Hae Kick-kanava ylhäältä ja napauta sydäntä tallentaaksesi sen tänne."
    override val historyEmptyTitle = "Katseluhistoria on tyhjä"
    override val historyEmptyBody = "Avaamasi striimit ja chatit näkyvät tässä automaattisesti."
    override val bookmarksEmptyBody = "Tallenna hetki striimin aikana kirjanmerkkipainikkeella."
    override val activeSessionsBanner = "Käynnissä olevia välilehtiä"
    override val returnToPlayer = "Palaa soittimeen"
    override val refreshAll = "Päivitä tilat"
    override val popularStartersTitle = "Pikavalinta"

    override val modeVideo = "Video"
    override val modeAudio = "Pelkkä ääni"
    override val modeChatOnly = "Pelkkä chat"
    override val rotateLandscape = "Vaakasuunta"
    override val rotatePortrait = "Pystysuunta"
    override val sleepTimer = "Uniajastin"
    override val sleepTimerOff = "Pois"
    override val bookmarkSaved = "Kirjanmerkki tallennettu"
    override val addBookmarkTitle = "Tallenna aikaleimakirjanmerkki"
    override val bookmarkNoteHint = "Muistiinpano (valinnainen)..."
    override val save = "Tallenna"
    override val cancel = "Peruuta"
    override val closeTab = "Sulje välilehti"
    override val addTab = "Uusi välilehti"
    override val maxTabsReached = "Välilehtien enimmäismäärä on täynnä"
    override val showTabs = "Näytä välilehdet"
    override val showChat = "Näytä chat"
    override val hideChat = "Piilota chat"
    override val audioOnlyHeadline = "Pelkkä äänitila käynnissä"
    override val chatOnlyHeadline = "Pelkkä chat -tila — ei video- tai äänivirtaa"
    override val reconnecting = "Yhdistetään uudelleen..."
    override val connecting = "Yhdistetään..."
    override val channelOfflineNote = "Kanava ei ole juuri nyt livessä. Live-chat on silti käytettävissä."
    override val retry = "Yritä uudelleen"
    override val sleepRemaining = "Uniajastin"
    override val backToLive = "Palaa liveen"
    override val unreadBgDivider = "Uudet viestit taustalla"
    override val jumpToMention = "Maininta"

    override val chatPlaceholder = "Lähetä viesti chattiin..."
    override val chatSignInPrompt = "Lukutila — kirjaudu Kick-tilillä lähettääksesi viestejä"
    override val chatSignInButton = "Kirjaudu"
    override val chatSearchHint = "Hae viestistä tai @käyttäjästä..."
    override val chatFilterAll = "Kaikki"
    override val chatFilterMentions = "Maininnat"
    override val chatFilterDeleted = "Poistetut"
    override val chatFilterBackground = "Taustalla"
    override val chatNoMatches = "Ei hakutuloksia"
    override val chatEmptyWaiting = "Odotetaan live-chat-viestejä..."
    override val modDeletedTag = "Poistettu"
    override val modTimeoutTag = "Jäähy"
    override val modBanTag = "Estetty"
    override val mentionBadge = "Maininta"
    override val actionCopy = "Kopioi viesti"
    override val actionReply = "Vastaa @käyttäjälle"
    override val actionAddHighlight = "Lisää korostuksiin"
    override val actionAddBlocked = "Lisää piilotettaviin sanoihin"
    override val actionBookmarkMsg = "Tallenna kirjanmerkiksi"
    override val copiedToast = "Kopioitu leikepöydälle"
    override val addedHighlightToast = "Lisätty korostussanoihin"
    override val addedBlockedToast = "Lisätty piilotettaviin sanoihin"
    override val sendFailedNoClientId = "KICK_CLIENT_ID puuttuu. Lisää se AI Studion Secrets-paneeliin."
    override val sendFailedError = "Viestin lähetys epäonnistui"

    override val tabHistory = "Historia"
    override val tabBookmarks = "Kirjanmerkit"
    override val delete = "Poista"

    override val settingsTitle = "Asetukset"
    override val settingsGroupCore = "Perusasetukset"
    override val settingsGroupExperience = "Chat ja kokemus"
    override val settingsGroupSystem = "Järjestelmä ja tili"

    override val catGeneral = "Yleiset ja kieli"; override val catGeneralSub = "Kieli, aloitusnäkymä ja sulkeminen"
    override val catPlayback = "Toisto ja näyttö"; override val catPlaybackSub = "Video, laatu, suunta ja taustatoisto"
    override val catChat = "Chat"; override val catChatSub = "Vieritys, sisältö, poistetut ja sanasuodatin"
    override val catAppearance = "Ulkoasu"; override val catAppearanceSub = "Tekstin koko, tiheys, merkit ja asettelu"
    override val catAlerts = "Hälytykset ja korostukset"; override val catAlertsSub = "Nimimerkki, avainsanat ja ilmoitukset"
    override val catMultistream = "Multistream"; override val catMultistreamSub = "Välilehtipalkki, pyyhkäisy ja enimmäismäärä"
    override val catPerformance = "Suorituskyky ja muisti"; override val catPerformanceSub = "Viestihistoria, puskuri ja välimuisti"
    override val catAccount = "Tili ja tietosuoja"; override val catAccountSub = "Kick-kirjautuminen, historia ja varmuuskopiot"
    override val catConnection = "Yhteys ja vianmääritys"; override val catConnectionSub = "Uudelleenyhdistys, API-tila ja loki"

    override val subPlaybackMain = "Toisto"
    override val subDisplayGestures = "Näyttö ja eleet"
    override val subChatBehavior = "Käyttäytyminen"
    override val subChatContent = "Viestien sisältö"
    override val subChatDeletedFilter = "Poistetut ja sanasuodatus"
    override val subAppearanceText = "Teksti ja tiheys"
    override val subAppearanceMarkers = "Värit ja merkinnät"
    override val subAppearanceLayout = "Vaakasuunnan asettelu"
    override val subAlertsMatching = "Tunnistus"
    override val subAlertsDelivery = "Korostus ja hälytystavat"
    override val subPerfHistory = "Viestihistoria ja muisti"
    override val subPerfVideo = "Video ja virransäästö"
    override val subPerfCache = "Välimuisti"
    override val subAccountKick = "Kick-tili"
    override val subAccountData = "Paikallinen data"
    override val subAccountBackup = "Varmuuskopiointi"
    override val subConnReconnect = "Chat-yhteys"
    override val subConnDiagnostics = "Tila ja diagnostiikka"

    override val setLangName = "Käyttöliittymän kieli"; override val setLangDesc = "Vaihda kieli heti ilman uudelleenkäynnistystä"
    override val setStartTabName = "Aloitusnäkymä"; override val setStartTabDesc = "Mihin välilehteen sovellus avautuu"
    override val setConfirmExitName = "Vahvista sovelluksen sulkeminen"; override val setConfirmExitDesc = "Kysy varmistus ennen poistumista"

    override val setDefaultOrientName = "Oletuskatselusuunta"; override val setDefaultOrientDesc = "Pystysuunta oletuksena tai vaakasuunta"
    override val setAutoRotateName = "Automaattinen kääntö"; override val setAutoRotateDesc = "Käännä näyttö laitteen sensorin mukaan"
    override val setDefaultModeName = "Oletuskatselutila"; override val setDefaultModeDesc = "Video, pelkkä ääni tai pelkkä chat"
    override val setBgActionName = "Toiminta sovelluksesta poistuttaessa"; override val setBgActionDesc = "Mitä videotilassa tapahtuu taustalle mentäessä"
    override val setDefaultQualityName = "Oletusvideolaatu"; override val setDefaultQualityDesc = "Automaattinen tai valittu tarkkuusraja"
    override val setAutoPlayName = "Automaattinen toisto"; override val setAutoPlayDesc = "Aloita toisto heti kanavan avautuessa"
    override val setKeepScreenName = "Pidä näyttö päällä"; override val setKeepScreenDesc = "Estä näytön sammuminen katselun aikana"
    override val setSleepDefaultName = "Oletusuniajastin"; override val setSleepDefaultDesc = "Pysäytä toisto asetetun ajan kuluttua"
    override val setSwipeGesturesName = "Eleohjaus soittimessa"; override val setSwipeGesturesDesc = "Kirkkaus ja äänenvoimakkuus pystyeleillä"
    override val bgAudio = "Taustaääni"; override val bgStop = "Pysäytä toisto"

    override val setFontSizeName = "Tekstin koko"; override val setFontSizeDesc = "Chat-viestien kirjasinkoko (sp)"
    override val setDensityName = "Viestien tiheys"; override val setDensityDesc = "Rivien välinen pystytila"
    override val setTimestampsName = "Näytä aikaleimat"; override val setTimestampsDesc = "Näytä viestin saapumisaika"
    override val set24hName = "24 tunnin kello"; override val set24hDesc = "Käytä 24 h -muotoa 12 h sijaan"
    override val setUserColorsName = "Käyttäjänimien värit"; override val setUserColorsDesc = "Näytä kunkin käyttäjän oma nimiväri"
    override val setBadgesName = "Roolimerkit"; override val setBadgesDesc = "Näytä moderaattori- ja tilaajamerkit"
    override val setAltRowsName = "Vuorotellen sävytetyt rivit"; override val setAltRowsDesc = "Paranna nopean chatin luettavuutta"
    override val setAutoScrollName = "Automaattinen vieritys"; override val setAutoScrollDesc = "Seuraa uusimpia viestejä livenä"
    override val setBgDividerName = "Taustaviestierotin"; override val setBgDividerDesc = "Erotinviiva taustalla saapuneille viesteille"
    override val setChatWidthName = "Vaakasuunnan chatin leveys"; override val setChatWidthDesc = "Osuus näytön leveydestä vaakasuunnassa"
    override val setChatSideName = "Vaakasuunnan chatin sijainti"; override val setChatSideDesc = "Oikea tai vasen reuna"
    override val setMaxSuggestionsName = "@-ehdotusten määrä"; override val setMaxSuggestionsDesc = "Enimmäismäärä kerralla ehdotettavia nimiä"
    override val setShowEmotesName = "Emote-kuvakkeet"; override val setShowEmotesDesc = "Muunna Kick-emote-merkinnät siisteiksi tunnisteiksi"
    override val sideRight = "Oikea"; override val sideLeft = "Vasen"
    override val densityCompact = "Tiivis"; override val densityNormal = "Normaali"; override val densityRelaxed = "Väljä"

    override val setMaxMessagesName = "Viestien enimmäismäärä"; override val setMaxMessagesDesc = "Montako viestiä säilytetään per kanava"
    override val setRetentionName = "Viestien säilytysaika"; override val setRetentionDesc = "Kauanko viestejä säilytetään paikallisesti"
    override val setProtectImpName = "Suojaa maininnat ja moderoidut"; override val setProtectImpDesc = "Säästä tärkeät viestit siivouksessa pisimpään"
    override val setBatchName = "Chatin päivitysnopeus"; override val setBatchDesc = "Ryhmittele nopea chat akun säästämiseksi"
    override val setHwDecodeName = "Laitteistokiihdytetty dekoodaus"; override val setHwDecodeDesc = "Suosi laitteen dekooderia (vähemmän akkua)"
    override val setHlsBufferName = "HLS-puskurin koko"; override val setHlsBufferDesc = "Matala viive vs. vakaa toisto"
    override val setAnimEmotesName = "Animoidut emotet"; override val setAnimEmotesDesc = "Poista käytöstä suorituskyvyn parantamiseksi"
    override val setBatterySaverName = "Akunsäästötila"; override val setBatterySaverDesc = "Vähentää animaatioita ja taustakuormitusta"
    override val setCacheSizeName = "Välimuistin enimmäiskoko"; override val setCacheSizeDesc = "Rajaa paikallisen kuva- ja datavälimuistin kokoa"
    override val clearCacheBtn = "Tyhjennä välimuisti nyt"
    override val cacheClearedToast = "Välimuisti tyhjennetty"
    override val retSession = "Istunto"
    override val ret1h = "1 t"
    override val ret6h = "6 t"
    override val ret24h = "24 t"; override val ret7d = "7 vrk"; override val retForever = "Pysyvästi"
    override val bufLow = "Matala viive"; override val bufBalanced = "Tasapainoinen"; override val bufStable = "Vakaa"
    override val batchRealtime = "Heti"

    override val setKeepDeletedName = "Säilytä poistetut viestit"; override val setKeepDeletedDesc = "Aina päällä — moderaattorin poistama teksti ei katoa. Merkintätyyli on Ulkoasu-valikossa."
    override val setDeletedStyleName = "Poistettujen merkintätyyli"; override val setDeletedStyleDesc = "Miten moderaattorin poistama viesti erotetaan"
    override val setShowModEventsName = "Jäähy- ja estotapahtumat"; override val setShowModEventsDesc = "Merkitse timeout- ja ban-tapahtumat chattiin"
    override val setShowSystemName = "Järjestelmäviestit"; override val setShowSystemDesc = "Näytä tilaus- ja lahjoitusilmoitukset"
    override val setBlockedWordsName = "Piilotettavat sanat"; override val setBlockedWordsDesc = "Piilottaa vain oman listan roskasanat (ei moderoituja)"
    override val styleMutedTag = "Himmeä merkki"; override val styleBorder = "Reunaviiva"; override val styleNone = "Ei merkintää"
    override val addWordHint = "Lisää sana tai fraasi..."

    override val setNicknameName = "Oma nimimerkki"; override val setNicknameDesc = "Tunnistetaan Kick-tilistä tai asetetaan käsin"
    override val setKeywordsName = "Korostettavat avainsanat"; override val setKeywordsDesc = "Hälyttävät sanat ja fraasit live-chatissa"
    override val setCaseSensitiveLabel = "Erottele isot/pienet"; override val setCaseSensitiveDesc = "Erota isot ja pienet kirjaimet (esim. Mod ≠ mod)"
    override val setWholeWordLabel = "Kokonainen sana"; override val setWholeWordDesc = "Tunnista vain kokonaiset sanat, ei osittaisia osumia"
    override val setHighlightColorName = "Korostusväri"; override val setHighlightColorDesc = "Mainintaviestien tehosteväri"
    override val colorKickGreen = "Kick-vihreä"; override val colorAmber = "Meripihka"; override val colorCyan = "Syaani"; override val colorPurple = "Violetti"
    override val setMentionSoundName = "Äänimerkki maininnasta"; override val setMentionSoundDesc = "Lyhyt äänimerkki osuman saapuessa"
    override val setMentionVibrateName = "Värinä maininnasta"; override val setMentionVibrateDesc = "Hienovarainen värinäpalaute"
    override val setMentionBgNotifName = "Ilmoitus taustalla"; override val setMentionBgNotifDesc = "Näytä ilmoitus maininnasta taustatoiston aikana"

    override val setTabAutoHideName = "Välilehtipalkin piilotusviive"; override val setTabAutoHideDesc = "Piilota palkki epäaktiivisuuden jälkeen"
    override val setSwipeTabsName = "Vaihda välilehteä pyyhkäisemällä"; override val setSwipeTabsDesc = "Vaakapyyhkäisy chat-alueella ja yläpalkissa"
    override val setKeepBgChatsName = "Taustavälilehtien chatit yhteydessä"; override val setKeepBgChatsDesc = "Kerää viestit ja maininnat muistakin välilehdistä"
    override val setTabBadgesName = "Välilehtien laskurit"; override val setTabBadgesDesc = "Näytä lukemattomat viestit ja mainintapisteet"
    override val setMaxTabsName = "Välilehtien enimmäismäärä"; override val setMaxTabsDesc = "Montako kanavaa voi olla auki yhtä aikaa"
    override val alwaysVisible = "Aina näkyvissä"

    override val setKickAccountName = "Kick-tili"
    override val setKickAccountDescConnected = "Yhdistetty:"
    override val setKickAccountDescDisconnected = "Ei kirjautunut — chat toimii lukutilassa"
    override val signInKick = "Kirjaudu Kick-tilillä"
    override val signOutKick = "Kirjaudu ulos"
    override val setSaveHistoryName = "Tallenna katseluhistoria"; override val setSaveHistoryDesc = "Pidä paikallinen lista katsotuista striimeistä"
    override val clearHistoryBtn = "Tyhjennä historia"; override val clearBookmarksBtn = "Tyhjennä kirjanmerkit"; override val clearFavoritesBtn = "Tyhjennä suosikit"
    override val backupExportBtn = "Vie varmuuskopio (JSON)"; override val backupImportBtn = "Tuo varmuuskopio"
    override val dataClearedToast = "Tiedot tyhjennetty"; override val backupDoneToast = "Varmuuskopio valmis"

    override val setAutoReconnectName = "Automaattinen uudelleenyhdistys"; override val setAutoReconnectDesc = "Yhdistä katkennut chat automaattisesti"
    override val setReconnectDelayName = "Uudelleenyhdistämisviive"; override val setReconnectDelayDesc = "Odotusaika ennen uutta yritystä"
    override val setDiagLogName = "Yhteysloki ja diagnostiikka"; override val setDiagLogDesc = "Viimeisimmät WebSocket- ja toistotapahtumat"
    override val setApiStatusName = "Kick API -tila"
    override val apiConfigured = "OAuth Client ID määritetty"
    override val apiNotConfigured = "Ei määritetty — lukutila toimii sellaisenaan"
    override val setAboutName = "Tietoja sovelluksesta"; override val setAboutDesc = "gStream v1.0 · Epävirallinen Kick.com-asiakassovellus"

    override val exitConfirmTitle = "Suljetaanko gStream?"
    override val exitConfirmBody = "Taustatoisto ja aktiiviset chat-yhteydet pysäytetään."
    override val exitConfirmYes = "Sulje"
    override val notifBackgroundPlaying = "Taustatoisto ja live-chat aktiivisina"
    override val notifMentionTitle = "Maininta chatissa"
}

object SwedishStrings : AppStrings {
    override val unofficialTag = "Kick.com-tittande & chatt"
    override val navHome = "Hem"
    override val navFavorites = "Favoriter"
    override val navHistory = "Historik"
    override val navSettings = "Inställningar"
    override val homeGreeting = "Direktsändningar"
    override val homeSubtitle = "OLED-tittande, bakgrundsljud och beständig chatt"
    override val searchChannelHint = "Kanalnamn (t.ex. xqc, trainwreckstv)..."
    override val openStream = "Öppna"
    override val addToMultistream = "Lägg i flik"
    override val openChatOnly = "Endast chatt"
    override val continueWatching = "Fortsätt titta"
    override val viewersLabel = "tittare"
    override val quickBookmarks = "Senaste bokmärken"
    override val favoritesEmptyTitle = "Inga favoritkanaler ännu"
    override val favoritesEmptyBody = "Sök upp en Kick-kanal och tryck på hjärtat för att spara den här."
    override val historyEmptyTitle = "Historiken är tom"
    override val historyEmptyBody = "Strömmar och chattar du öppnar visas här automatiskt."
    override val bookmarksEmptyBody = "Spara ett ögonblick under strömmen med bokmärkesknappen."
    override val activeSessionsBanner = "Aktiva flikar"
    override val returnToPlayer = "Tillbaka till spelaren"
    override val refreshAll = "Uppdatera"
    override val popularStartersTitle = "Snabbval"
    override val modeVideo = "Video"
    override val modeAudio = "Endast ljud"
    override val modeChatOnly = "Endast chatt"
    override val rotateLandscape = "Liggande"
    override val rotatePortrait = "Stående"
    override val sleepTimer = "Insomningstimer"
    override val sleepTimerOff = "Av"
    override val bookmarkSaved = "Bokmärke sparat"
    override val addBookmarkTitle = "Spara tidsstämpel"
    override val bookmarkNoteHint = "Anteckning (valfri)..."
    override val save = "Spara"
    override val cancel = "Avbryt"
    override val closeTab = "Stäng flik"
    override val addTab = "Ny flik"
    override val maxTabsReached = "Max antal flikar nått"
    override val showTabs = "Visa flikar"
    override val showChat = "Visa chatt"
    override val hideChat = "Dölj chatt"
    override val audioOnlyHeadline = "Endast ljud aktivt"
    override val chatOnlyHeadline = "Endast chatt — ingen video eller ljudström"
    override val reconnecting = "Återansluter..."
    override val connecting = "Ansluter..."
    override val channelOfflineNote = "Kanalen är inte live just nu. Livechatten är ändå tillgänglig."
    override val retry = "Försök igen"
    override val sleepRemaining = "Timer"
    override val backToLive = "Tillbaka live"
    override val unreadBgDivider = "Nya meddelanden i bakgrunden"
    override val jumpToMention = "Omnämnande"
    override val chatPlaceholder = "Skicka meddelande i chatten..."
    override val chatSignInPrompt = "Läsläge — logga in med Kick för att skicka meddelanden"
    override val chatSignInButton = "Logga in"
    override val chatSearchHint = "Sök i meddelande eller @användare..."
    override val chatFilterAll = "Alla"
    override val chatFilterMentions = "Omnämningar"
    override val chatFilterDeleted = "Raderade"
    override val chatFilterBackground = "Bakgrund"
    override val chatNoMatches = "Inga träffar"
    override val chatEmptyWaiting = "Väntar på livechatt..."
    override val modDeletedTag = "Raderad"
    override val modTimeoutTag = "Timeout"
    override val modBanTag = "Bannlyst"
    override val mentionBadge = "Omnämning"
    override val actionCopy = "Kopiera text"
    override val actionReply = "Svara @användare"
    override val actionAddHighlight = "Lägg till i markeringar"
    override val actionAddBlocked = "Lägg till i dolda ord"
    override val actionBookmarkMsg = "Spara som bokmärke"
    override val copiedToast = "Kopierat"
    override val addedHighlightToast = "Tillagd i markeringar"
    override val addedBlockedToast = "Tillagd i dolda ord"
    override val sendFailedNoClientId = "KICK_CLIENT_ID saknas i Secrets-panelen."
    override val sendFailedError = "Kunde inte skicka meddelandet"
    override val tabHistory = "Historik"
    override val tabBookmarks = "Bokmärken"
    override val delete = "Radera"
    override val settingsTitle = "Inställningar"
    override val settingsGroupCore = "Grundinställningar"
    override val settingsGroupExperience = "Chatt och upplevelse"
    override val settingsGroupSystem = "System och konto"

    override val catGeneral = "Allmänt och språk"; override val catGeneralSub = "Språk, startvy och avslut"
    override val catPlayback = "Uppspelning och skärm"; override val catPlaybackSub = "Video, kvalitet, riktning och bakgrund"
    override val catChat = "Chatt"; override val catChatSub = "Rullning, innehåll, raderade och ordfilter"
    override val catAppearance = "Utseende"; override val catAppearanceSub = "Textstorlek, täthet, märken och layout"
    override val catAlerts = "Varningar och markeringar"; override val catAlertsSub = "Smeknamn, nyckelord och notiser"
    override val catMultistream = "Multistream"; override val catMultistreamSub = "Flikfält, svep och maxantal"
    override val catPerformance = "Prestanda och minne"; override val catPerformanceSub = "Historikgräns, buffert och cache"
    override val catAccount = "Konto och integritet"; override val catAccountSub = "Kick-inloggning, historik och säkerhetskopior"
    override val catConnection = "Anslutning och felsökning"; override val catConnectionSub = "Återanslutning, API-status och logg"

    override val subPlaybackMain = "Uppspelning"
    override val subDisplayGestures = "Skärm och gester"
    override val subChatBehavior = "Beteende"
    override val subChatContent = "Innehåll"
    override val subChatDeletedFilter = "Raderade och ordfilter"
    override val subAppearanceText = "Text och täthet"
    override val subAppearanceMarkers = "Färger och markörer"
    override val subAppearanceLayout = "Liggande layout"
    override val subAlertsMatching = "Matchning"
    override val subAlertsDelivery = "Markering och aviseringar"
    override val subPerfHistory = "Meddelandehistorik och minne"
    override val subPerfVideo = "Video och energispar"
    override val subPerfCache = "Cache"
    override val subAccountKick = "Kick-konto"
    override val subAccountData = "Lokal data"
    override val subAccountBackup = "Säkerhetskopiering"
    override val subConnReconnect = "Chattanslutning"
    override val subConnDiagnostics = "Status och logg"

    override val setLangName = "Gränssnittets språk"; override val setLangDesc = "Byt språk direkt utan omstart"
    override val setStartTabName = "Startvy"; override val setStartTabDesc = "Vilken flik appen öppnar"
    override val setConfirmExitName = "Bekräfta avslut"; override val setConfirmExitDesc = "Fråga innan appen stängs"
    override val setDefaultOrientName = "Standardriktning"; override val setDefaultOrientDesc = "Stående som standard eller liggande"
    override val setAutoRotateName = "Automatisk rotation"; override val setAutoRotateDesc = "Rotera skärmen med sensorn"
    override val setDefaultModeName = "Standardläge"; override val setDefaultModeDesc = "Video, endast ljud eller endast chatt"
    override val setBgActionName = "Vid bakgrundsläge"; override val setBgActionDesc = "Vad som händer när du lämnar appen"
    override val setDefaultQualityName = "Standardkvalitet"; override val setDefaultQualityDesc = "Automatisk eller vald maxupplösning"
    override val setAutoPlayName = "Automatisk uppspelning"; override val setAutoPlayDesc = "Starta direkt när kanalen öppnas"
    override val setKeepScreenName = "Håll skärmen tänd"; override val setKeepScreenDesc = "Förhindra viloläge vid tittande"
    override val setSleepDefaultName = "Standardtimer"; override val setSleepDefaultDesc = "Stoppa uppspelningen automatiskt"
    override val setSwipeGesturesName = "Svepgester i spelaren"; override val setSwipeGesturesDesc = "Ljusstyrka och volym med vertikalsvep"
    override val bgAudio = "Bakgrundsljud"; override val bgStop = "Stoppa"
    override val setFontSizeName = "Textstorlek"; override val setFontSizeDesc = "Chattens teckenstorlek (sp)"
    override val setDensityName = "Radtäthet"; override val setDensityDesc = "Vertikalt utrymme mellan meddelanden"
    override val setTimestampsName = "Visa tidsstämplar"; override val setTimestampsDesc = "Visa tid för varje meddelande"
    override val set24hName = "24-timmarsklocka"; override val set24hDesc = "Använd 24h-format"
    override val setUserColorsName = "Användarnamnsfärger"; override val setUserColorsDesc = "Visa individuella namnfärger"
    override val setBadgesName = "Rollmärken"; override val setBadgesDesc = "Visa moderator- och prenumerantmärken"
    override val setAltRowsName = "Varannan rad tonad"; override val setAltRowsDesc = "Lättare att följa snabb chatt"
    override val setAutoScrollName = "Autorullning"; override val setAutoScrollDesc = "Följ senaste meddelanden live"
    override val setBgDividerName = "Bakgrundsavdelare"; override val setBgDividerDesc = "Linje för meddelanden tagna i bakgrunden"
    override val setChatWidthName = "Chattbredd (liggande)"; override val setChatWidthDesc = "Andel av skärmbredden"
    override val setChatSideName = "Chattens sida"; override val setChatSideDesc = "Höger eller vänster kant"
    override val setMaxSuggestionsName = "Antal @-förslag"; override val setMaxSuggestionsDesc = "Max förslag åt gången"
    override val setShowEmotesName = "Emotes"; override val setShowEmotesDesc = "Visa Kick-emotes snyggt"
    override val sideRight = "Höger"; override val sideLeft = "Vänster"
    override val densityCompact = "Kompakt"; override val densityNormal = "Normal"; override val densityRelaxed = "Luftig"
    override val setMaxMessagesName = "Max antal meddelanden"; override val setMaxMessagesDesc = "Sparade meddelanden per kanal"
    override val setRetentionName = "Lagringstid"; override val setRetentionDesc = "Hur länge meddelanden behålls lokalt"
    override val setProtectImpName = "Skydda omnämningar & mod"; override val setProtectImpDesc = "Behåll viktiga meddelanden längst"
    override val setBatchName = "Uppdateringsintervall"; override val setBatchDesc = "Gruppera snabb chatt för batteribesparing"
    override val setHwDecodeName = "Hårdvaruavkodning"; override val setHwDecodeDesc = "Föredra hårdvara för lägre batteriförbrukning"
    override val setHlsBufferName = "HLS-buffert"; override val setHlsBufferDesc = "Låg fördröjning eller stabil ström"
    override val setAnimEmotesName = "Animerade emotes"; override val setAnimEmotesDesc = "Stäng av för bättre prestanda"
    override val setBatterySaverName = "Batterisparläge"; override val setBatterySaverDesc = "Minskar animationer och bakgrundslast"
    override val setCacheSizeName = "Max cachestorlek"; override val setCacheSizeDesc = "Begränsa lokal bild- och datacache"
    override val clearCacheBtn = "Rensa cache nu"
    override val cacheClearedToast = "Cache rensad"
    override val retSession = "Session"
    override val ret24h = "24 h"; override val ret7d = "7 d"; override val retForever = "Alltid"
    override val bufLow = "Låg latens"; override val bufBalanced = "Balanserad"; override val bufStable = "Stabil"
    override val batchRealtime = "Direkt"
    override val setKeepDeletedName = "Behåll raderade meddelanden"; override val setKeepDeletedDesc = "Alltid på — raderad text tas aldrig bort. Markeringsstil finns under Utseende."
    override val setDeletedStyleName = "Markeringsstil för raderade"; override val setDeletedStyleDesc = "Hur modererade meddelanden visas"
    override val setShowModEventsName = "Timeout- och ban-händelser"; override val setShowModEventsDesc = "Visa modereringshändelser i chatten"
    override val setShowSystemName = "Systemmeddelanden"; override val setShowSystemDesc = "Visa prenumerationshändelser"
    override val setBlockedWordsName = "Dolda ord"; override val setBlockedWordsDesc = "Döljer endast din egen ordlista"
    override val styleMutedTag = "Diskret etikett"; override val styleBorder = "Kantlinje"; override val styleNone = "Ingen"
    override val addWordHint = "Lägg till ord eller fras..."
    override val setNicknameName = "Eget smeknamn"; override val setNicknameDesc = "Hämtas från Kick eller anges manuellt"
    override val setKeywordsName = "Markeringsord"; override val setKeywordsDesc = "Ord och fraser som utlöser varning"
    override val setCaseSensitiveLabel = "Skiftlägeskänslig"; override val setCaseSensitiveDesc = "Skilj på stora och små bokstäver"
    override val setWholeWordLabel = "Helt ord"; override val setWholeWordDesc = "Matcha endast hela ord, inte delar av ord"
    override val setHighlightColorName = "Markeringsfärg"; override val setHighlightColorDesc = "Accentfärg för träffar"
    override val colorKickGreen = "Kick-grön"; override val colorAmber = "Bärnsten"; override val colorCyan = "Cyan"; override val colorPurple = "Lila"
    override val setMentionSoundName = "Ljudsignal"; override val setMentionSoundDesc = "Kort ljud vid omnämnande"
    override val setMentionVibrateName = "Vibration"; override val setMentionVibrateDesc = "Diskret vibration vid träff"
    override val setMentionBgNotifName = "Bakgrundsnotis"; override val setMentionBgNotifDesc = "Visa notis vid bakgrundsuppspelning"
    override val setTabAutoHideName = "Dölj flikfältet efter"; override val setTabAutoHideDesc = "Automatisk döljning vid inaktivitet"
    override val setSwipeTabsName = "Svep för att byta flik"; override val setSwipeTabsDesc = "Horisontalsvep i chatt och övre fält"
    override val setKeepBgChatsName = "Håll dolda flikars chattar aktiva"; override val setKeepBgChatsDesc = "Ta emot meddelanden även i andra flikar"
    override val setTabBadgesName = "Flikräknare"; override val setTabBadgesDesc = "Visa olästa meddelanden och omnämnanden"
    override val setMaxTabsName = "Max antal flikar"; override val setMaxTabsDesc = "Samtidiga kanaler i multistream"
    override val alwaysVisible = "Alltid synlig"
    override val setKickAccountName = "Kick-konto"
    override val setKickAccountDescConnected = "Ansluten:"
    override val setKickAccountDescDisconnected = "Ej inloggad — chatten är i läsläge"
    override val signInKick = "Logga in med Kick"
    override val signOutKick = "Logga ut"
    override val setSaveHistoryName = "Spara historik"; override val setSaveHistoryDesc = "Behåll lokal lista över strömmar"
    override val clearHistoryBtn = "Rensa historik"; override val clearBookmarksBtn = "Rensa bokmärken"; override val clearFavoritesBtn = "Rensa favoriter"
    override val backupExportBtn = "Exportera säkerhetskopia"; override val backupImportBtn = "Importera säkerhetskopia"
    override val dataClearedToast = "Data rensad"; override val backupDoneToast = "Säkerhetskopia klar"
    override val setAutoReconnectName = "Automatisk återanslutning"; override val setAutoReconnectDesc = "Återanslut bruten chatt automatiskt"
    override val setReconnectDelayName = "Återanslutningsfördröjning"; override val setReconnectDelayDesc = "Väntetid före nytt försök"
    override val setDiagLogName = "Anslutningslogg"; override val setDiagLogDesc = "Senaste WebSocket- och spelarhändelser"
    override val setApiStatusName = "Kick API-status"
    override val apiConfigured = "OAuth Client ID konfigurerat"
    override val apiNotConfigured = "Ej konfigurerat — läsläge fungerar direkt"
    override val setAboutName = "Om appen"; override val setAboutDesc = "gStream v1.0 · Inofficiell Kick.com-klient"
    override val exitConfirmTitle = "Stäng gStream?"
    override val exitConfirmBody = "Bakgrundsuppspelning och chattanslutningar stoppas."
    override val exitConfirmYes = "Stäng"
    override val notifBackgroundPlaying = "Bakgrundsuppspelning och livechatt aktiva"
    override val notifMentionTitle = "Omnämning i chatten"
}

object EnglishStrings : AppStrings {
    override val unofficialTag = "Kick.com viewer & chat"
    override val navHome = "Home"
    override val navFavorites = "Favorites"
    override val navHistory = "History"
    override val navSettings = "Settings"
    override val homeGreeting = "Live Streams"
    override val homeSubtitle = "OLED viewing, background audio & persistent chat"
    override val searchChannelHint = "Channel slug (e.g. xqc, trainwreckstv)..."
    override val openStream = "Open"
    override val addToMultistream = "Add tab"
    override val openChatOnly = "Chat only"
    override val continueWatching = "Continue watching"
    override val viewersLabel = "viewers"
    override val quickBookmarks = "Recent bookmarks"
    override val favoritesEmptyTitle = "No favorite channels yet"
    override val favoritesEmptyBody = "Search a Kick channel above and tap the heart to pin it here."
    override val historyEmptyTitle = "Watch history is empty"
    override val historyEmptyBody = "Streams and chats you open appear here automatically."
    override val bookmarksEmptyBody = "Save any moment during playback with the bookmark button."
    override val activeSessionsBanner = "Active stream tabs"
    override val returnToPlayer = "Return to player"
    override val refreshAll = "Refresh"
    override val popularStartersTitle = "Quick channels"
    override val modeVideo = "Video"
    override val modeAudio = "Audio only"
    override val modeChatOnly = "Chat only"
    override val rotateLandscape = "Landscape"
    override val rotatePortrait = "Portrait"
    override val sleepTimer = "Sleep timer"
    override val sleepTimerOff = "Off"
    override val bookmarkSaved = "Bookmark saved"
    override val addBookmarkTitle = "Save timestamp bookmark"
    override val bookmarkNoteHint = "Optional note..."
    override val save = "Save"
    override val cancel = "Cancel"
    override val closeTab = "Close tab"
    override val addTab = "New tab"
    override val maxTabsReached = "Maximum number of tabs reached"
    override val showTabs = "Show tabs"
    override val showChat = "Show chat"
    override val hideChat = "Hide chat"
    override val audioOnlyHeadline = "Audio-only playback active"
    override val chatOnlyHeadline = "Chat-only mode — no video or audio stream"
    override val reconnecting = "Reconnecting..."
    override val connecting = "Connecting..."
    override val channelOfflineNote = "Channel is currently offline. Live chat remains available."
    override val retry = "Retry"
    override val sleepRemaining = "Sleep"
    override val backToLive = "Back to live"
    override val unreadBgDivider = "New messages received in background"
    override val jumpToMention = "Mention"
    override val chatPlaceholder = "Send a message..."
    override val chatSignInPrompt = "Read-only mode — sign in with Kick to send messages"
    override val chatSignInButton = "Sign in"
    override val chatSearchHint = "Search message or @user..."
    override val chatFilterAll = "All"
    override val chatFilterMentions = "Mentions"
    override val chatFilterDeleted = "Deleted"
    override val chatFilterBackground = "Background"
    override val chatNoMatches = "No matches found"
    override val chatEmptyWaiting = "Waiting for live chat messages..."
    override val modDeletedTag = "Deleted"
    override val modTimeoutTag = "Timeout"
    override val modBanTag = "Banned"
    override val mentionBadge = "Mention"
    override val actionCopy = "Copy message"
    override val actionReply = "Reply @user"
    override val actionAddHighlight = "Add to highlights"
    override val actionAddBlocked = "Add to hidden words"
    override val actionBookmarkMsg = "Save as bookmark"
    override val copiedToast = "Copied to clipboard"
    override val addedHighlightToast = "Added to highlight words"
    override val addedBlockedToast = "Added to hidden words"
    override val sendFailedNoClientId = "KICK_CLIENT_ID is not set in the Secrets panel."
    override val sendFailedError = "Failed to send message"
    override val tabHistory = "History"
    override val tabBookmarks = "Bookmarks"
    override val delete = "Delete"
    override val settingsTitle = "Settings"
    override val settingsGroupCore = "Basics"
    override val settingsGroupExperience = "Chat & Experience"
    override val settingsGroupSystem = "System & Account"

    override val catGeneral = "General & Language"; override val catGeneralSub = "Language, start tab, and exit prompt"
    override val catPlayback = "Playback & Display"; override val catPlaybackSub = "Video, quality, orientation, and background"
    override val catChat = "Chat"; override val catChatSub = "Scroll, content, deleted messages, and filter"
    override val catAppearance = "Appearance"; override val catAppearanceSub = "Font size, density, markers, and layout"
    override val catAlerts = "Alerts & Highlights"; override val catAlertsSub = "Nickname, keywords, and notifications"
    override val catMultistream = "Multistream"; override val catMultistreamSub = "Tab bar, swipe switching, and max tabs"
    override val catPerformance = "Performance & Memory"; override val catPerformanceSub = "History limit, buffer, and cache"
    override val catAccount = "Account & Privacy"; override val catAccountSub = "Kick sign-in, history, and backups"
    override val catConnection = "Connection & Diagnostics"; override val catConnectionSub = "Auto-reconnect, API status, and logs"

    override val subPlaybackMain = "Playback"
    override val subDisplayGestures = "Display & Gestures"
    override val subChatBehavior = "Behavior"
    override val subChatContent = "Message Content"
    override val subChatDeletedFilter = "Deleted & Word Filter"
    override val subAppearanceText = "Text & Density"
    override val subAppearanceMarkers = "Colors & Markers"
    override val subAppearanceLayout = "Landscape Layout"
    override val subAlertsMatching = "Matching"
    override val subAlertsDelivery = "Highlight & Delivery"
    override val subPerfHistory = "Message History & Memory"
    override val subPerfVideo = "Video & Battery"
    override val subPerfCache = "Cache"
    override val subAccountKick = "Kick Account"
    override val subAccountData = "Local Data"
    override val subAccountBackup = "Backup"
    override val subConnReconnect = "Chat Connection"
    override val subConnDiagnostics = "Status & Diagnostics"

    override val setLangName = "App language"; override val setLangDesc = "Switches immediately without restarting"
    override val setStartTabName = "Start tab"; override val setStartTabDesc = "Screen shown when opening the app"
    override val setConfirmExitName = "Confirm before exit"; override val setConfirmExitDesc = "Ask before closing the app"
    override val setDefaultOrientName = "Default orientation"; override val setDefaultOrientDesc = "Open channels in portrait or landscape"
    override val setAutoRotateName = "Auto-rotate"; override val setAutoRotateDesc = "Follow device rotation sensor"
    override val setDefaultModeName = "Default playback mode"; override val setDefaultModeDesc = "Video, audio only, or chat only"
    override val setBgActionName = "When leaving app (video)"; override val setBgActionDesc = "Choose PiP, background audio, or stop"
    override val setDefaultQualityName = "Default video quality"; override val setDefaultQualityDesc = "Auto or maximum resolution target"
    override val setAutoPlayName = "Auto-play on open"; override val setAutoPlayDesc = "Start playing right after opening a channel"
    override val setKeepScreenName = "Keep screen on"; override val setKeepScreenDesc = "Prevent sleep while watching"
    override val setSleepDefaultName = "Default sleep timer"; override val setSleepDefaultDesc = "Stop playback automatically after timer"
    override val setSwipeGesturesName = "Player swipe gestures"; override val setSwipeGesturesDesc = "Adjust brightness & volume vertically"
    override val bgAudio = "Background audio"; override val bgStop = "Stop playback"
    override val setFontSizeName = "Chat text size"; override val setFontSizeDesc = "Message font size (sp)"
    override val setDensityName = "Message density"; override val setDensityDesc = "Vertical spacing between messages"
    override val setTimestampsName = "Show timestamps"; override val setTimestampsDesc = "Show message arrival time"
    override val set24hName = "24-hour clock"; override val set24hDesc = "Use 24h instead of 12h format"
    override val setUserColorsName = "Username colors"; override val setUserColorsDesc = "Display per-user name colors"
    override val setBadgesName = "Role badges"; override val setBadgesDesc = "Display moderator and subscriber badges"
    override val setAltRowsName = "Alternating row tint"; override val setAltRowsDesc = "Easier scanning in fast chats"
    override val setAutoScrollName = "Auto-scroll"; override val setAutoScrollDesc = "Keep pinned to newest live messages"
    override val setBgDividerName = "Background divider"; override val setBgDividerDesc = "Mark messages received in background"
    override val setChatWidthName = "Landscape chat width"; override val setChatWidthDesc = "Share of screen width in split view"
    override val setChatSideName = "Landscape chat side"; override val setChatSideDesc = "Right or left edge"
    override val setMaxSuggestionsName = "Max @-suggestions"; override val setMaxSuggestionsDesc = "Number of usernames suggested at once"
    override val setShowEmotesName = "Emote icons"; override val setShowEmotesDesc = "Render Kick emote codes cleanly"
    override val sideRight = "Right"; override val sideLeft = "Left"
    override val densityCompact = "Compact"; override val densityNormal = "Normal"; override val densityRelaxed = "Relaxed"
    override val setMaxMessagesName = "Max messages per channel"; override val setMaxMessagesDesc = "Limit retained chat history per channel"
    override val setRetentionName = "Message retention"; override val setRetentionDesc = "How long messages stay saved locally"
    override val setProtectImpName = "Protect mentions & mod events"; override val setProtectImpDesc = "Keep important messages longest during prune"
    override val setBatchName = "Chat update interval"; override val setBatchDesc = "Batch fast chat updates to save battery"
    override val setHwDecodeName = "Hardware video decoding"; override val setHwDecodeDesc = "Prefer hardware decoder for efficiency"
    override val setHlsBufferName = "HLS buffer profile"; override val setHlsBufferDesc = "Balance low latency vs. stability"
    override val setAnimEmotesName = "Animated emotes"; override val setAnimEmotesDesc = "Disable to improve performance & battery"
    override val setBatterySaverName = "Battery saver mode"; override val setBatterySaverDesc = "Reduce animations and background load"
    override val setCacheSizeName = "Max cache size"; override val setCacheSizeDesc = "Cap local image and data cache size"
    override val clearCacheBtn = "Clear cache now"
    override val cacheClearedToast = "Cache cleared"
    override val retSession = "Session"
    override val ret24h = "24 h"; override val ret7d = "7 d"; override val retForever = "Forever"
    override val bufLow = "Low latency"; override val bufBalanced = "Balanced"; override val bufStable = "Stable"
    override val batchRealtime = "Instant"
    override val setKeepDeletedName = "Keep deleted messages"; override val setKeepDeletedDesc = "Always on — mod-deleted text is never removed. Marker style is in Appearance."
    override val setDeletedStyleName = "Deleted message marker"; override val setDeletedStyleDesc = "How mod-deleted messages are indicated"
    override val setShowModEventsName = "Timeout & ban events"; override val setShowModEventsDesc = "Show timeout and ban notices in chat"
    override val setShowSystemName = "System messages"; override val setShowSystemDesc = "Show subscription & gift alerts"
    override val setBlockedWordsName = "Hidden words"; override val setBlockedWordsDesc = "Only hides your own spam filter list (never mod-deleted)"
    override val styleMutedTag = "Muted tag"; override val styleBorder = "Amber border"; override val styleNone = "No marker"
    override val addWordHint = "Add word or phrase..."
    override val setNicknameName = "Your nickname"; override val setNicknameDesc = "Uses Kick account or manual entry"
    override val setKeywordsName = "Highlight keywords"; override val setKeywordsDesc = "Words and phrases triggering alerts"
    override val setCaseSensitiveLabel = "Case sensitive"; override val setCaseSensitiveDesc = "Distinguish uppercase and lowercase letters"
    override val setWholeWordLabel = "Whole word"; override val setWholeWordDesc = "Match whole words only, not partial substrings"
    override val setHighlightColorName = "Highlight color"; override val setHighlightColorDesc = "Accent color for matched messages"
    override val colorKickGreen = "Kick Green"; override val colorAmber = "Amber"; override val colorCyan = "Cyan"; override val colorPurple = "Purple"
    override val setMentionSoundName = "Mention sound"; override val setMentionSoundDesc = "Play a subtle chime on match"
    override val setMentionVibrateName = "Mention vibration"; override val setMentionVibrateDesc = "Light haptic feedback on match"
    override val setMentionBgNotifName = "Background notification"; override val setMentionBgNotifDesc = "Notify if mentioned during background play"
    override val setTabAutoHideName = "Tab bar auto-hide"; override val setTabAutoHideDesc = "Hide tabs after inactivity"
    override val setSwipeTabsName = "Swipe to switch tabs"; override val setSwipeTabsDesc = "Horizontal swipe in chat & tab header"
    override val setKeepBgChatsName = "Keep hidden tab chats connected"; override val setKeepBgChatsDesc = "Receive messages & mentions in inactive tabs"
    override val setTabBadgesName = "Tab counters"; override val setTabBadgesDesc = "Show unread counts and mention dots"
    override val setMaxTabsName = "Max multistream tabs"; override val setMaxTabsDesc = "Simultaneous open channels (2–6)"
    override val alwaysVisible = "Always visible"
    override val setKickAccountName = "Kick account"
    override val setKickAccountDescConnected = "Connected:"
    override val setKickAccountDescDisconnected = "Signed out — read-only live chat"
    override val signInKick = "Sign in with Kick"
    override val signOutKick = "Sign out"
    override val setSaveHistoryName = "Save watch history"; override val setSaveHistoryDesc = "Store local history of watched channels"
    override val clearHistoryBtn = "Clear history"; override val clearBookmarksBtn = "Clear bookmarks"; override val clearFavoritesBtn = "Clear favorites"
    override val backupExportBtn = "Export backup (JSON)"; override val backupImportBtn = "Import backup"
    override val dataClearedToast = "Data cleared"; override val backupDoneToast = "Backup ready"
    override val setAutoReconnectName = "Auto-reconnect chat"; override val setAutoReconnectDesc = "Reconnect dropped WebSocket automatically"
    override val setReconnectDelayName = "Reconnect delay"; override val setReconnectDelayDesc = "Wait time before retrying"
    override val setDiagLogName = "Connection diagnostics"; override val setDiagLogDesc = "Recent WebSocket & playback events"
    override val setApiStatusName = "Kick API status"
    override val apiConfigured = "OAuth Client ID configured"
    override val apiNotConfigured = "Not set — read-only chat works immediately"
    override val setAboutName = "About"; override val setAboutDesc = "gStream v1.0 · Unofficial Kick.com client"
    override val exitConfirmTitle = "Close gStream?"
    override val exitConfirmBody = "Background playback and live chat connections will stop."
    override val exitConfirmYes = "Close"
    override val notifBackgroundPlaying = "Background playback & live chat active"
    override val notifMentionTitle = "Mention in chat"
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.FI -> FinnishStrings
    AppLanguage.SV -> SwedishStrings
    AppLanguage.EN -> EnglishStrings
}

val LocalAppStrings = compositionLocalOf<AppStrings> { FinnishStrings }

val appStrings: AppStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalAppStrings.current
