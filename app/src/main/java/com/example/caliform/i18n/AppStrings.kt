package com.example.caliform.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.caliform.model.AthleteClass
import com.example.caliform.model.BodyArea
import com.example.caliform.model.Conquista
import com.example.caliform.model.ConquistaCategoria
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.Equipment

@Immutable
data class QuickPromptPreset(
    val chipLabel: String,
    val promptText: String
)

@Immutable
data class AppStrings(
    val language: AppLanguage,
    val stringsMap: Map<String, String>,
    val weekDays: List<String>,
    val coachQuickPrompts: List<QuickPromptPreset>,
    val profileLevelChoices: List<String>,
    val conquistaTitles: Map<String, String>,
    val conquistaDescs: Map<String, String>
) {
    val parkSubtitle: String get() = stringsMap["parkSubtitle"].orEmpty()
    val splashCheckingSession: String get() = stringsMap["splashCheckingSession"].orEmpty()
    val splashSyncingAccount: String get() = stringsMap["splashSyncingAccount"].orEmpty()
    val splashFooterSuffix: String get() = stringsMap["splashFooterSuffix"].orEmpty()
    val authSubtitle: String get() = stringsMap["authSubtitle"].orEmpty()
    val authCardTitle: String get() = stringsMap["authCardTitle"].orEmpty()
    val authCardHeadline: String get() = stringsMap["authCardHeadline"].orEmpty()
    val authBenefit1: String get() = stringsMap["authBenefit1"].orEmpty()
    val authBenefit2: String get() = stringsMap["authBenefit2"].orEmpty()
    val authBenefit3: String get() = stringsMap["authBenefit3"].orEmpty()
    val authGoogleButton: String get() = stringsMap["authGoogleButton"].orEmpty()
    val authErrActivityUnavailable: String get() = stringsMap["authErrActivityUnavailable"].orEmpty()
    val authErrOauthMissing: String get() = stringsMap["authErrOauthMissing"].orEmpty()
    val authErrFirebase: String get() = stringsMap["authErrFirebase"].orEmpty()
    val authErrInvalidCred: String get() = stringsMap["authErrInvalidCred"].orEmpty()
    val authErrNoGoogleAccount: String get() = stringsMap["authErrNoGoogleAccount"].orEmpty()
    val authErrGoogleFailedPrefix: String get() = stringsMap["authErrGoogleFailedPrefix"].orEmpty()
    val authErrUnexpectedPrefix: String get() = stringsMap["authErrUnexpectedPrefix"].orEmpty()
    val authErrSilentFailed: String get() = stringsMap["authErrSilentFailed"].orEmpty()
    val navWorkouts: String get() = stringsMap["navWorkouts"].orEmpty()
    val navExercises: String get() = stringsMap["navExercises"].orEmpty()
    val navCoach: String get() = stringsMap["navCoach"].orEmpty()
    val navHistory: String get() = stringsMap["navHistory"].orEmpty()
    val navProfile: String get() = stringsMap["navProfile"].orEmpty()
    val daysUnit: String get() = stringsMap["daysUnit"].orEmpty()
    val navSectionHeader: String get() = stringsMap["navSectionHeader"].orEmpty()
    val navWorkoutsSub: String get() = stringsMap["navWorkoutsSub"].orEmpty()
    val navExercisesSub: String get() = stringsMap["navExercisesSub"].orEmpty()
    val navCoachSub: String get() = stringsMap["navCoachSub"].orEmpty()
    val navProfileSub: String get() = stringsMap["navProfileSub"].orEmpty()
    val navSettings: String get() = stringsMap["navSettings"].orEmpty()
    val navSettingsSub: String get() = stringsMap["navSettingsSub"].orEmpty()
    val logoutButton: String get() = stringsMap["logoutButton"].orEmpty()
    val logoutDesc: String get() = stringsMap["logoutDesc"].orEmpty()
    val closeText: String get() = stringsMap["closeText"].orEmpty()
    val statWorkouts: String get() = stringsMap["statWorkouts"].orEmpty()
    val statMinutes: String get() = stringsMap["statMinutes"].orEmpty()
    val statStreak: String get() = stringsMap["statStreak"].orEmpty()
    val statMastered: String get() = stringsMap["statMastered"].orEmpty()
    val pointsSuffix: String get() = stringsMap["pointsSuffix"].orEmpty()
    val workoutsTitle: String get() = stringsMap["workoutsTitle"].orEmpty()
    val workoutsSubtitle: String get() = stringsMap["workoutsSubtitle"].orEmpty()
    val weekendRestNotice: String get() = stringsMap["weekendRestNotice"].orEmpty()
    val equipmentFilterLabel: String get() = stringsMap["equipmentFilterLabel"].orEmpty()
    val filterAll: String get() = stringsMap["filterAll"].orEmpty()
    val levelBeginnerSub: String get() = stringsMap["levelBeginnerSub"].orEmpty()
    val levelIntermediateSub: String get() = stringsMap["levelIntermediateSub"].orEmpty()
    val levelAdvancedSub: String get() = stringsMap["levelAdvancedSub"].orEmpty()
    val collapseText: String get() = stringsMap["collapseText"].orEmpty()
    val expandText: String get() = stringsMap["expandText"].orEmpty()
    val workoutsCountSuffix: String get() = stringsMap["workoutsCountSuffix"].orEmpty()
    val noWorkoutsFilterMsg: String get() = stringsMap["noWorkoutsFilterMsg"].orEmpty()
    val startButton: String get() = stringsMap["startButton"].orEmpty()
    val startWorkoutDesc: String get() = stringsMap["startWorkoutDesc"].orEmpty()
    val searchExercisePlaceholder: String get() = stringsMap["searchExercisePlaceholder"].orEmpty()
    val searchDesc: String get() = stringsMap["searchDesc"].orEmpty()
    val clearSearchDesc: String get() = stringsMap["clearSearchDesc"].orEmpty()
    val exercisesCountSuffix: String get() = stringsMap["exercisesCountSuffix"].orEmpty()
    val clearFilters: String get() = stringsMap["clearFilters"].orEmpty()
    val noExercisesFound: String get() = stringsMap["noExercisesFound"].orEmpty()
    val adjustFiltersHint: String get() = stringsMap["adjustFiltersHint"].orEmpty()
    val allAreasChip: String get() = stringsMap["allAreasChip"].orEmpty()
    val allLevelsChip: String get() = stringsMap["allLevelsChip"].orEmpty()
    val anyEquipmentChip: String get() = stringsMap["anyEquipmentChip"].orEmpty()
    val masteredLabel: String get() = stringsMap["masteredLabel"].orEmpty()
    val masterLabel: String get() = stringsMap["masterLabel"].orEmpty()
    val masteryDesc: String get() = stringsMap["masteryDesc"].orEmpty()
    val viewExerciseDesc: String get() = stringsMap["viewExerciseDesc"].orEmpty()
    val backDesc: String get() = stringsMap["backDesc"].orEmpty()
    val equipmentSectionLabel: String get() = stringsMap["equipmentSectionLabel"].orEmpty()
    val musclesHeader: String get() = stringsMap["musclesHeader"].orEmpty()
    val primaryMusclesLabel: String get() = stringsMap["primaryMusclesLabel"].orEmpty()
    val secondaryMusclesLabel: String get() = stringsMap["secondaryMusclesLabel"].orEmpty()
    val tabTechnique: String get() = stringsMap["tabTechnique"].orEmpty()
    val tabCuesMistakes: String get() = stringsMap["tabCuesMistakes"].orEmpty()
    val tabTimer: String get() = stringsMap["tabTimer"].orEmpty()
    val phaseSetupHeader: String get() = stringsMap["phaseSetupHeader"].orEmpty()
    val phaseExecutionHeader: String get() = stringsMap["phaseExecutionHeader"].orEmpty()
    val breathingHeader: String get() = stringsMap["breathingHeader"].orEmpty()
    val coachCuesHeader: String get() = stringsMap["coachCuesHeader"].orEmpty()
    val mistakesHeader: String get() = stringsMap["mistakesHeader"].orEmpty()
    val setTimerHeader: String get() = stringsMap["setTimerHeader"].orEmpty()
    val setTimerSubtitle: String get() = stringsMap["setTimerSubtitle"].orEmpty()
    val timerActive: String get() = stringsMap["timerActive"].orEmpty()
    val timerReady: String get() = stringsMap["timerReady"].orEmpty()
    val timerPause: String get() = stringsMap["timerPause"].orEmpty()
    val timerStart: String get() = stringsMap["timerStart"].orEmpty()
    val timerResetDesc: String get() = stringsMap["timerResetDesc"].orEmpty()
    val progressionHeader: String get() = stringsMap["progressionHeader"].orEmpty()
    val easierPrev: String get() = stringsMap["easierPrev"].orEmpty()
    val baseLevel: String get() = stringsMap["baseLevel"].orEmpty()
    val harderNext: String get() = stringsMap["harderNext"].orEmpty()
    val maxLevel: String get() = stringsMap["maxLevel"].orEmpty()
    val exitWorkoutDesc: String get() = stringsMap["exitWorkoutDesc"].orEmpty()
    val finishEarlyButton: String get() = stringsMap["finishEarlyButton"].orEmpty()
    val workoutSummaryTitle: String get() = stringsMap["workoutSummaryTitle"].orEmpty()
    val zeroExercisesTitle: String get() = stringsMap["zeroExercisesTitle"].orEmpty()
    val validationHeader: String get() = stringsMap["validationHeader"].orEmpty()
    val statusValidated: String get() = stringsMap["statusValidated"].orEmpty()
    val statusSkipped: String get() = stringsMap["statusSkipped"].orEmpty()
    val zeroCompletedWarning: String get() = stringsMap["zeroCompletedWarning"].orEmpty()
    val exitWithoutSaving: String get() = stringsMap["exitWithoutSaving"].orEmpty()
    val ratingHeader: String get() = stringsMap["ratingHeader"].orEmpty()
    val starDescPrefix: String get() = stringsMap["starDescPrefix"].orEmpty()
    val notesOptionalHeader: String get() = stringsMap["notesOptionalHeader"].orEmpty()
    val notesPlaceholder: String get() = stringsMap["notesPlaceholder"].orEmpty()
    val saveErrorFallback: String get() = stringsMap["saveErrorFallback"].orEmpty()
    val savingToCloud: String get() = stringsMap["savingToCloud"].orEmpty()
    val phaseWork: String get() = stringsMap["phaseWork"].orEmpty()
    val phaseRest: String get() = stringsMap["phaseRest"].orEmpty()
    val statusPaused: String get() = stringsMap["statusPaused"].orEmpty()
    val unitSec: String get() = stringsMap["unitSec"].orEmpty()
    val antiCheatWorkTip: String get() = stringsMap["antiCheatWorkTip"].orEmpty()
    val antiCheatRestTip: String get() = stringsMap["antiCheatRestTip"].orEmpty()
    val skipExerciseDesc: String get() = stringsMap["skipExerciseDesc"].orEmpty()
    val playDesc: String get() = stringsMap["playDesc"].orEmpty()
    val pauseDesc: String get() = stringsMap["pauseDesc"].orEmpty()
    val cuesHeader: String get() = stringsMap["cuesHeader"].orEmpty()
    val rankingLabel: String get() = stringsMap["rankingLabel"].orEmpty()
    val completedLabel: String get() = stringsMap["completedLabel"].orEmpty()
    val historyHeaderPrefix: String get() = stringsMap["historyHeaderPrefix"].orEmpty()
    val historyTitle: String get() = stringsMap["historyTitle"].orEmpty()
    val sessionsCountSuffix: String get() = stringsMap["sessionsCountSuffix"].orEmpty()
    val clearAllText: String get() = stringsMap["clearAllText"].orEmpty()
    val noWorkoutsRecorded: String get() = stringsMap["noWorkoutsRecorded"].orEmpty()
    val doWorkoutToRecord: String get() = stringsMap["doWorkoutToRecord"].orEmpty()
    val clearHistoryDialogTitle: String get() = stringsMap["clearHistoryDialogTitle"].orEmpty()
    val clearHistoryDialogBody: String get() = stringsMap["clearHistoryDialogBody"].orEmpty()
    val clearAction: String get() = stringsMap["clearAction"].orEmpty()
    val cancelAction: String get() = stringsMap["cancelAction"].orEmpty()
    val todayLabel: String get() = stringsMap["todayLabel"].orEmpty()
    val yesterdayLabel: String get() = stringsMap["yesterdayLabel"].orEmpty()
    val profileLanguageTitle: String get() = stringsMap["profileLanguageTitle"].orEmpty()
    val profileLanguageSubtitle: String get() = stringsMap["profileLanguageSubtitle"].orEmpty()
    val profileLanguageSyncedNote: String get() = stringsMap["profileLanguageSyncedNote"].orEmpty()
    val profileActiveLanguageLabel: String get() = stringsMap["profileActiveLanguageLabel"].orEmpty()
    val profileSelectLanguageButton: String get() = stringsMap["profileSelectLanguageButton"].orEmpty()
    val profileSelectLanguageTitle: String get() = stringsMap["profileSelectLanguageTitle"].orEmpty()
    val profileEditGoalDesc: String get() = stringsMap["profileEditGoalDesc"].orEmpty()
    val editProfileTitle: String get() = stringsMap["editProfileTitle"].orEmpty()
    val editNameLabel: String get() = stringsMap["editNameLabel"].orEmpty()
    val editLevelLabel: String get() = stringsMap["editLevelLabel"].orEmpty()
    val editGoalLabel: String get() = stringsMap["editGoalLabel"].orEmpty()
    val saveAction: String get() = stringsMap["saveAction"].orEmpty()
    val streakDaysLabel: String get() = stringsMap["streakDaysLabel"].orEmpty()
    val completedWorkoutsLabel: String get() = stringsMap["completedWorkoutsLabel"].orEmpty()
    val weeklyRankingPrefix: String get() = stringsMap["weeklyRankingPrefix"].orEmpty()
    val currentWeekFallback: String get() = stringsMap["currentWeekFallback"].orEmpty()
    val rankingScheduleSub: String get() = stringsMap["rankingScheduleSub"].orEmpty()
    val athletesCountSuffix: String get() = stringsMap["athletesCountSuffix"].orEmpty()
    val podiumPlace1: String get() = stringsMap["podiumPlace1"].orEmpty()
    val podiumPlace2: String get() = stringsMap["podiumPlace2"].orEmpty()
    val podiumPlace3: String get() = stringsMap["podiumPlace3"].orEmpty()
    val noWeeklyPointsEmpty: String get() = stringsMap["noWeeklyPointsEmpty"].orEmpty()
    val youBadge: String get() = stringsMap["youBadge"].orEmpty()
    val weeklyRulesTitle: String get() = stringsMap["weeklyRulesTitle"].orEmpty()
    val weeklyRulesBody: String get() = stringsMap["weeklyRulesBody"].orEmpty()
    val logoutUpper: String get() = stringsMap["logoutUpper"].orEmpty()
    val lastWeekPrefix: String get() = stringsMap["lastWeekPrefix"].orEmpty()
    val chartTitle: String get() = stringsMap["chartTitle"].orEmpty()
    val chartSubtitle: String get() = stringsMap["chartSubtitle"].orEmpty()
    val chartBars: String get() = stringsMap["chartBars"].orEmpty()
    val chartLine: String get() = stringsMap["chartLine"].orEmpty()
    val chartEmptyHint: String get() = stringsMap["chartEmptyHint"].orEmpty()
    val chartTotalPrefix: String get() = stringsMap["chartTotalPrefix"].orEmpty()
    val chartAvgPrefix: String get() = stringsMap["chartAvgPrefix"].orEmpty()
    val chartAvgSuffix: String get() = stringsMap["chartAvgSuffix"].orEmpty()
    val chartTrendUp: String get() = stringsMap["chartTrendUp"].orEmpty()
    val chartTrendDown: String get() = stringsMap["chartTrendDown"].orEmpty()
    val currentClassHeader: String get() = stringsMap["currentClassHeader"].orEmpty()
    val nextClassPrefix: String get() = stringsMap["nextClassPrefix"].orEmpty()
    val maxClassLabel: String get() = stringsMap["maxClassLabel"].orEmpty()
    val medalRoomHeader: String get() = stringsMap["medalRoomHeader"].orEmpty()
    val medalGoldName: String get() = stringsMap["medalGoldName"].orEmpty()
    val medalSilverName: String get() = stringsMap["medalSilverName"].orEmpty()
    val medalBronzeName: String get() = stringsMap["medalBronzeName"].orEmpty()
    val totalSuffix: String get() = stringsMap["totalSuffix"].orEmpty()
    val achievementsTitle: String get() = stringsMap["achievementsTitle"].orEmpty()
    val achievementUnlockedBadge: String get() = stringsMap["achievementUnlockedBadge"].orEmpty()
    val achievementLockedDesc: String get() = stringsMap["achievementLockedDesc"].orEmpty()
    val achievementCompletedPct: String get() = stringsMap["achievementCompletedPct"].orEmpty()
    val achievementToUnlock: String get() = stringsMap["achievementToUnlock"].orEmpty()
    val achievementCurrentProgress: String get() = stringsMap["achievementCurrentProgress"].orEmpty()
    val coachTitle: String get() = stringsMap["coachTitle"].orEmpty()
    val coachOnline: String get() = stringsMap["coachOnline"].orEmpty()
    val coachTabChat: String get() = stringsMap["coachTabChat"].orEmpty()
    val coachTabEquipment: String get() = stringsMap["coachTabEquipment"].orEmpty()
    val coachInputPlaceholder: String get() = stringsMap["coachInputPlaceholder"].orEmpty()
    val coachSendDesc: String get() = stringsMap["coachSendDesc"].orEmpty()
    val coachResetAiDesc: String get() = stringsMap["coachResetAiDesc"].orEmpty()
    val coachResetSuccessNotice: String get() = stringsMap["coachResetSuccessNotice"].orEmpty()
    val coachPreparingText: String get() = stringsMap["coachPreparingText"].orEmpty()
    val coachSuggestedWorkout: String get() = stringsMap["coachSuggestedWorkout"].orEmpty()
    val coachAcceptMission: String get() = stringsMap["coachAcceptMission"].orEmpty()
    val coachRejectMission: String get() = stringsMap["coachRejectMission"].orEmpty()
    val coachMissionAccepted: String get() = stringsMap["coachMissionAccepted"].orEmpty()
    val coachMissionRejected: String get() = stringsMap["coachMissionRejected"].orEmpty()
    val coachParkEquipmentTitle: String get() = stringsMap["coachParkEquipmentTitle"].orEmpty()
    val coachChooseEquipment: String get() = stringsMap["coachChooseEquipment"].orEmpty()
    val coachLevelHeader: String get() = stringsMap["coachLevelHeader"].orEmpty()
    val coachDurationHeader: String get() = stringsMap["coachDurationHeader"].orEmpty()
    val coachSliderHint: String get() = stringsMap["coachSliderHint"].orEmpty()
    val coachStartGeneratedWorkout: String get() = stringsMap["coachStartGeneratedWorkout"].orEmpty()
    val levelBeginner: String get() = stringsMap["levelBeginner"].orEmpty()
    val levelIntermediate: String get() = stringsMap["levelIntermediate"].orEmpty()
    val levelAdvanced: String get() = stringsMap["levelAdvanced"].orEmpty()
    val areaUpper: String get() = stringsMap["areaUpper"].orEmpty()
    val areaCore: String get() = stringsMap["areaCore"].orEmpty()
    val areaLower: String get() = stringsMap["areaLower"].orEmpty()
    val areaSkills: String get() = stringsMap["areaSkills"].orEmpty()
    val classBronze: String get() = stringsMap["classBronze"].orEmpty()
    val classPrata: String get() = stringsMap["classPrata"].orEmpty()
    val classOuro: String get() = stringsMap["classOuro"].orEmpty()
    val classPlatina: String get() = stringsMap["classPlatina"].orEmpty()
    val classEsmeralda: String get() = stringsMap["classEsmeralda"].orEmpty()
    val classDiamante: String get() = stringsMap["classDiamante"].orEmpty()
    val eqShort175: String get() = stringsMap["eqShort175"].orEmpty()
    val eqShort225: String get() = stringsMap["eqShort225"].orEmpty()
    val eqShortParallels: String get() = stringsMap["eqShortParallels"].orEmpty()
    val eqShortBench: String get() = stringsMap["eqShortBench"].orEmpty()
    val eqShortFloor: String get() = stringsMap["eqShortFloor"].orEmpty()
    val eqDisplay175: String get() = stringsMap["eqDisplay175"].orEmpty()
    val eqDisplay225: String get() = stringsMap["eqDisplay225"].orEmpty()
    val eqDisplayParallels: String get() = stringsMap["eqDisplayParallels"].orEmpty()
    val eqDisplayBench: String get() = stringsMap["eqDisplayBench"].orEmpty()
    val eqDisplayFloor: String get() = stringsMap["eqDisplayFloor"].orEmpty()
    val eqDesc175: String get() = stringsMap["eqDesc175"].orEmpty()
    val eqDesc225: String get() = stringsMap["eqDesc225"].orEmpty()
    val eqDescParallels: String get() = stringsMap["eqDescParallels"].orEmpty()
    val eqDescBench: String get() = stringsMap["eqDescBench"].orEmpty()
    val eqDescFloor: String get() = stringsMap["eqDescFloor"].orEmpty()
    val rankBadgeZeroFmt: String get() = stringsMap["rankBadgeZeroFmt"].orEmpty()
    val rankBadgeActiveFmt: String get() = stringsMap["rankBadgeActiveFmt"].orEmpty()
    val rankBadgeNoRankFmt: String get() = stringsMap["rankBadgeNoRankFmt"].orEmpty()
    val classProgressFmt: String get() = stringsMap["classProgressFmt"].orEmpty()
    val classMaxFmt: String get() = stringsMap["classMaxFmt"].orEmpty()
    val playerDoneFmt: String get() = stringsMap["playerDoneFmt"].orEmpty()
    val playerRoundFmt: String get() = stringsMap["playerRoundFmt"].orEmpty()
    val completedOutOfTotalFmt: String get() = stringsMap["completedOutOfTotalFmt"].orEmpty()
    val saveWorkoutBtnFmt: String get() = stringsMap["saveWorkoutBtnFmt"].orEmpty()
    val studentWorkoutsFmt: String get() = stringsMap["studentWorkoutsFmt"].orEmpty()
    val conquistaPodiumActive: String get() = stringsMap["conquistaPodiumActive"].orEmpty()
    val conquistaProgressUnitPodium: String get() = stringsMap["conquistaProgressUnitPodium"].orEmpty()
    val conquistaProgressUnitWorkouts: String get() = stringsMap["conquistaProgressUnitWorkouts"].orEmpty()
    val conquistaProgressUnitDays: String get() = stringsMap["conquistaProgressUnitDays"].orEmpty()
    val conquistaProgressUnitMin: String get() = stringsMap["conquistaProgressUnitMin"].orEmpty()
    val conquistaProgressUnitMissions: String get() = stringsMap["conquistaProgressUnitMissions"].orEmpty()
    val aiIntroWithHistoryFmt: String get() = stringsMap["aiIntroWithHistoryFmt"].orEmpty()
    val aiIntroFreshFmt: String get() = stringsMap["aiIntroFreshFmt"].orEmpty()
    val aiRecommendedBalanceTitle: String get() = stringsMap["aiRecommendedBalanceTitle"].orEmpty()
    val aiRecommendedBalanceSub: String get() = stringsMap["aiRecommendedBalanceSub"].orEmpty()
    val aiStarterTitle: String get() = stringsMap["aiStarterTitle"].orEmpty()
    val aiStarterSub: String get() = stringsMap["aiStarterSub"].orEmpty()
    val aiAcceptConfirmFmt: String get() = stringsMap["aiAcceptConfirmFmt"].orEmpty()
    val aiAltMissionTitle: String get() = stringsMap["aiAltMissionTitle"].orEmpty()
    val aiAltMissionSub: String get() = stringsMap["aiAltMissionSub"].orEmpty()
    val aiRejectMsg: String get() = stringsMap["aiRejectMsg"].orEmpty()
    val aiWorkoutDoneNoticeFmt: String get() = stringsMap["aiWorkoutDoneNoticeFmt"].orEmpty()
    val aiAdaptiveWorkoutDesc: String get() = stringsMap["aiAdaptiveWorkoutDesc"].orEmpty()
    val aiPlanTitleFmt: String get() = stringsMap["aiPlanTitleFmt"].orEmpty()
    val aiPlanSub: String get() = stringsMap["aiPlanSub"].orEmpty()
    val aiPlanDescFmt: String get() = stringsMap["aiPlanDescFmt"].orEmpty()
    val aiCustomMissionTitle: String get() = stringsMap["aiCustomMissionTitle"].orEmpty()
    val aiCustomMissionDesc: String get() = stringsMap["aiCustomMissionDesc"].orEmpty()
    val settingsTitle: String get() = stringsMap["settingsTitle"].orEmpty()
    val settingsSubtitle: String get() = stringsMap["settingsSubtitle"].orEmpty()
    val settingsSecAppearanceTitle: String get() = stringsMap["settingsSecAppearanceTitle"].orEmpty()
    val settingsThemeLabel: String get() = stringsMap["settingsThemeLabel"].orEmpty()
    val settingsThemeDark: String get() = stringsMap["settingsThemeDark"].orEmpty()
    val settingsThemeLight: String get() = stringsMap["settingsThemeLight"].orEmpty()
    val settingsThemeSyncedNote: String get() = stringsMap["settingsThemeSyncedNote"].orEmpty()
    val settingsSecWorkoutTitle: String get() = stringsMap["settingsSecWorkoutTitle"].orEmpty()
    val settingsRestTimerLabel: String get() = stringsMap["settingsRestTimerLabel"].orEmpty()
    val settingsRestTimerSub: String get() = stringsMap["settingsRestTimerSub"].orEmpty()
    val settingsSoundLabel: String get() = stringsMap["settingsSoundLabel"].orEmpty()
    val settingsSoundSub: String get() = stringsMap["settingsSoundSub"].orEmpty()
    val settingsVibrationLabel: String get() = stringsMap["settingsVibrationLabel"].orEmpty()
    val settingsVibrationSub: String get() = stringsMap["settingsVibrationSub"].orEmpty()
    val settingsKeepScreenLabel: String get() = stringsMap["settingsKeepScreenLabel"].orEmpty()
    val settingsKeepScreenSub: String get() = stringsMap["settingsKeepScreenSub"].orEmpty()
    val settingsSecParkAiTitle: String get() = stringsMap["settingsSecParkAiTitle"].orEmpty()
    val settingsHabitualEquipmentLabel: String get() = stringsMap["settingsHabitualEquipmentLabel"].orEmpty()
    val settingsHabitualEquipmentSub: String get() = stringsMap["settingsHabitualEquipmentSub"].orEmpty()
    val settingsBaseLevelLabel: String get() = stringsMap["settingsBaseLevelLabel"].orEmpty()
    val settingsInjuryLabel: String get() = stringsMap["settingsInjuryLabel"].orEmpty()
    val settingsInjuryPlaceholder: String get() = stringsMap["settingsInjuryPlaceholder"].orEmpty()
    val settingsInjuryHelper: String get() = stringsMap["settingsInjuryHelper"].orEmpty()
    val settingsInjurySaveButton: String get() = stringsMap["settingsInjurySaveButton"].orEmpty()
    val settingsInjurySavedSnack: String get() = stringsMap["settingsInjurySavedSnack"].orEmpty()
    val settingsSecAccountTitle: String get() = stringsMap["settingsSecAccountTitle"].orEmpty()
    val settingsAnonymousLabel: String get() = stringsMap["settingsAnonymousLabel"].orEmpty()
    val settingsAnonymousSub: String get() = stringsMap["settingsAnonymousSub"].orEmpty()
    val anonymousAthleteLabel: String get() = stringsMap["anonymousAthleteLabel"].orEmpty()
    val settingsDeleteAccountButton: String get() = stringsMap["settingsDeleteAccountButton"].orEmpty()
    val settingsDeleteStep1Title: String get() = stringsMap["settingsDeleteStep1Title"].orEmpty()
    val settingsDeleteStep1Body: String get() = stringsMap["settingsDeleteStep1Body"].orEmpty()
    val settingsDeleteStep1Confirm: String get() = stringsMap["settingsDeleteStep1Confirm"].orEmpty()
    val settingsDeleteStep2Title: String get() = stringsMap["settingsDeleteStep2Title"].orEmpty()
    val settingsDeleteStep2Body: String get() = stringsMap["settingsDeleteStep2Body"].orEmpty()
    val settingsDeleteStep2Confirm: String get() = stringsMap["settingsDeleteStep2Confirm"].orEmpty()
    val settingsDeleteReauthError: String get() = stringsMap["settingsDeleteReauthError"].orEmpty()
    val settingsDeleteGenericError: String get() = stringsMap["settingsDeleteGenericError"].orEmpty()
    val settingsDeletingAccount: String get() = stringsMap["settingsDeletingAccount"].orEmpty()

    // Fase 18: Contactos, Chat, Perfil Público, Avatares, Notificações e 30 Conquistas
    val navContacts: String get() = stringsMap["navContacts"].orEmpty()
    val navContactsSub: String get() = stringsMap["navContactsSub"].orEmpty()
    val contactsTitle: String get() = stringsMap["contactsTitle"].orEmpty()
    val contactsSubtitle: String get() = stringsMap["contactsSubtitle"].orEmpty()
    val contactsSearchPlaceholder: String get() = stringsMap["contactsSearchPlaceholder"].orEmpty()
    val contactsSearchButton: String get() = stringsMap["contactsSearchButton"].orEmpty()
    val contactsSearching: String get() = stringsMap["contactsSearching"].orEmpty()
    val contactsUserFoundTitle: String get() = stringsMap["contactsUserFoundTitle"].orEmpty()
    val contactsSendRequestButton: String get() = stringsMap["contactsSendRequestButton"].orEmpty()
    val contactsRequestSentSnack: String get() = stringsMap["contactsRequestSentSnack"].orEmpty()
    val contactsAlreadyFriendsLabel: String get() = stringsMap["contactsAlreadyFriendsLabel"].orEmpty()
    val contactsRequestPendingSentLabel: String get() = stringsMap["contactsRequestPendingSentLabel"].orEmpty()
    val contactsUserNotFound: String get() = stringsMap["contactsUserNotFound"].orEmpty()
    val contactsInvalidEmail: String get() = stringsMap["contactsInvalidEmail"].orEmpty()
    val contactsSelfSearchError: String get() = stringsMap["contactsSelfSearchError"].orEmpty()
    val contactsPendingRequestsHeader: String get() = stringsMap["contactsPendingRequestsHeader"].orEmpty()
    val contactsAcceptButton: String get() = stringsMap["contactsAcceptButton"].orEmpty()
    val contactsDeclineButton: String get() = stringsMap["contactsDeclineButton"].orEmpty()
    val contactsMyFriendsHeader: String get() = stringsMap["contactsMyFriendsHeader"].orEmpty()
    val contactsNoFriendsTitle: String get() = stringsMap["contactsNoFriendsTitle"].orEmpty()
    val contactsNoFriendsBody: String get() = stringsMap["contactsNoFriendsBody"].orEmpty()
    val contactsTapToChat: String get() = stringsMap["contactsTapToChat"].orEmpty()
    val contactsNewFriendReqSub: String get() = stringsMap["contactsNewFriendReqSub"].orEmpty()

    val chatInputPlaceholder: String get() = stringsMap["chatInputPlaceholder"].orEmpty()
    val chatSendDesc: String get() = stringsMap["chatSendDesc"].orEmpty()
    val chatOpenProfileDesc: String get() = stringsMap["chatOpenProfileDesc"].orEmpty()
    val chatEmptyTitle: String get() = stringsMap["chatEmptyTitle"].orEmpty()
    val chatEmptyBody: String get() = stringsMap["chatEmptyBody"].orEmpty()
    val chatFriendsOnlyNotice: String get() = stringsMap["chatFriendsOnlyNotice"].orEmpty()

    val publicProfileTitle: String get() = stringsMap["publicProfileTitle"].orEmpty()
    val publicProfileAddFriend: String get() = stringsMap["publicProfileAddFriend"].orEmpty()
    val publicProfileRequestPending: String get() = stringsMap["publicProfileRequestPending"].orEmpty()
    val publicProfileAcceptRequest: String get() = stringsMap["publicProfileAcceptRequest"].orEmpty()
    val publicProfileSendMessage: String get() = stringsMap["publicProfileSendMessage"].orEmpty()
    val publicProfileRemoveFriend: String get() = stringsMap["publicProfileRemoveFriend"].orEmpty()
    val publicProfileRemoveConfirmTitle: String get() = stringsMap["publicProfileRemoveConfirmTitle"].orEmpty()
    val publicProfileRemoveConfirmBody: String get() = stringsMap["publicProfileRemoveConfirmBody"].orEmpty()
    val publicProfileRemoveAction: String get() = stringsMap["publicProfileRemoveAction"].orEmpty()
    val publicProfileStatsHeader: String get() = stringsMap["publicProfileStatsHeader"].orEmpty()
    val publicProfileAchievementsHeader: String get() = stringsMap["publicProfileAchievementsHeader"].orEmpty()
    val publicProfileAnonymousLocked: String get() = stringsMap["publicProfileAnonymousLocked"].orEmpty()
    val publicProfileNotFound: String get() = stringsMap["publicProfileNotFound"].orEmpty()

    val avatarChangePhotoDesc: String get() = stringsMap["avatarChangePhotoDesc"].orEmpty()
    val photoViewerChangePhotoButton: String get() = stringsMap["photoViewerChangePhotoButton"].orEmpty()
    val avatarPhotoUpdatedSnack: String get() = stringsMap["avatarPhotoUpdatedSnack"].orEmpty()
    val avatarPhotoErrorSnack: String get() = stringsMap["avatarPhotoErrorSnack"].orEmpty()
    val settingsProfilePhotoTitle: String get() = stringsMap["settingsProfilePhotoTitle"].orEmpty()
    val settingsProfilePhotoSub: String get() = stringsMap["settingsProfilePhotoSub"].orEmpty()
    val settingsChangePhotoButton: String get() = stringsMap["settingsChangePhotoButton"].orEmpty()
    val settingsRemovePhotoButton: String get() = stringsMap["settingsRemovePhotoButton"].orEmpty()

    val settingsSecNotificationsTitle: String get() = stringsMap["settingsSecNotificationsTitle"].orEmpty()
    val settingsNotifMessagesLabel: String get() = stringsMap["settingsNotifMessagesLabel"].orEmpty()
    val settingsNotifMessagesSub: String get() = stringsMap["settingsNotifMessagesSub"].orEmpty()
    val settingsNotifMotivationLabel: String get() = stringsMap["settingsNotifMotivationLabel"].orEmpty()
    val settingsNotifMotivationSub: String get() = stringsMap["settingsNotifMotivationSub"].orEmpty()
    val settingsNotifUpdatesLabel: String get() = stringsMap["settingsNotifUpdatesLabel"].orEmpty()
    val settingsNotifUpdatesSub: String get() = stringsMap["settingsNotifUpdatesSub"].orEmpty()
    val settingsNotifPermissionNeeded: String get() = stringsMap["settingsNotifPermissionNeeded"].orEmpty()
    val settingsNotifGrantPermission: String get() = stringsMap["settingsNotifGrantPermission"].orEmpty()
    val notifChannelMessagesTitle: String get() = stringsMap["notifChannelMessagesTitle"].orEmpty()
    val notifChannelMessagesDesc: String get() = stringsMap["notifChannelMessagesDesc"].orEmpty()
    val notifChannelMotivationTitle: String get() = stringsMap["notifChannelMotivationTitle"].orEmpty()
    val notifChannelMotivationDesc: String get() = stringsMap["notifChannelMotivationDesc"].orEmpty()
    val notifChannelUpdatesTitle: String get() = stringsMap["notifChannelUpdatesTitle"].orEmpty()
    val notifChannelUpdatesDesc: String get() = stringsMap["notifChannelUpdatesDesc"].orEmpty()
    val notifNewMessageTitleFmt: String get() = stringsMap["notifNewMessageTitleFmt"].orEmpty()
    val notifNewMessageFallbackBody: String get() = stringsMap["notifNewMessageFallbackBody"].orEmpty()
    val notifFriendRequestTitle: String get() = stringsMap["notifFriendRequestTitle"].orEmpty()
    val notifFriendRequestBodyFmt: String get() = stringsMap["notifFriendRequestBodyFmt"].orEmpty()
    val notifMotivationBodyTitle: String get() = stringsMap["notifMotivationBodyTitle"].orEmpty()
    val notifMotivationBodyText: String get() = stringsMap["notifMotivationBodyText"].orEmpty()

    val conquistaCatAll: String get() = stringsMap["conquistaCatAll"].orEmpty()
    val conquistaCatStreaks: String get() = stringsMap["conquistaCatStreaks"].orEmpty()
    val conquistaCatMissions: String get() = stringsMap["conquistaCatMissions"].orEmpty()
    val conquistaCatTime: String get() = stringsMap["conquistaCatTime"].orEmpty()
    val conquistaCatSocial: String get() = stringsMap["conquistaCatSocial"].orEmpty()
    val conquistaCatMisc: String get() = stringsMap["conquistaCatMisc"].orEmpty()
    val conquistaProgressUnitAccess: String get() = stringsMap["conquistaProgressUnitAccess"].orEmpty()
    val conquistaProgressUnitLevels: String get() = stringsMap["conquistaProgressUnitLevels"].orEmpty()
    val conquistaProgressUnitFriends: String get() = stringsMap["conquistaProgressUnitFriends"].orEmpty()
    val conquistaProgressUnitMessages: String get() = stringsMap["conquistaProgressUnitMessages"].orEmpty()
    val conquistaProgressUnitAchievements: String get() = stringsMap["conquistaProgressUnitAchievements"].orEmpty()
    val conquistaUnlockedLabel: String get() = stringsMap["conquistaUnlockedLabel"].orEmpty()

    val achievementsViewMore: String get() = stringsMap["achievementsViewMore"].orEmpty()
    val achievementsScreenTitle: String get() = stringsMap["achievementsScreenTitle"].orEmpty()
    val achievementsFilterAll: String get() = stringsMap["achievementsFilterAll"].orEmpty()
    val achievementsFilterUnlocked: String get() = stringsMap["achievementsFilterUnlocked"].orEmpty()
    val achievementsFilterLocked: String get() = stringsMap["achievementsFilterLocked"].orEmpty()

    val chatEditMessage: String get() = stringsMap["chatEditMessage"].orEmpty()
    val chatDeleteMessage: String get() = stringsMap["chatDeleteMessage"].orEmpty()
    val chatEditedLabel: String get() = stringsMap["chatEditedLabel"].orEmpty()
    val chatEditDialogTitle: String get() = stringsMap["chatEditDialogTitle"].orEmpty()
    val chatEditSaveAction: String get() = stringsMap["chatEditSaveAction"].orEmpty()
    val chatDeleteDialogTitle: String get() = stringsMap["chatDeleteDialogTitle"].orEmpty()
    val chatDeleteDialogBody: String get() = stringsMap["chatDeleteDialogBody"].orEmpty()
    val chatDeleteConfirmAction: String get() = stringsMap["chatDeleteConfirmAction"].orEmpty()
    val chatEditWindowExpired: String get() = stringsMap["chatEditWindowExpired"].orEmpty()
    val chatDeleteWindowExpired: String get() = stringsMap["chatDeleteWindowExpired"].orEmpty()

    // Visualizador 3D e Notificacoes com Fuso Horario / Localizacao
    val viewer3dBadge: String get() = stringsMap["viewer3dBadge"].orEmpty()
    val viewer3dLoading: String get() = stringsMap["viewer3dLoading"].orEmpty()
    val viewer3dHint: String get() = stringsMap["viewer3dHint"].orEmpty()
    val viewer3dPlayDesc: String get() = stringsMap["viewer3dPlayDesc"].orEmpty()
    val viewer3dPauseDesc: String get() = stringsMap["viewer3dPauseDesc"].orEmpty()
    val viewer3dZoomInDesc: String get() = stringsMap["viewer3dZoomInDesc"].orEmpty()
    val viewer3dZoomOutDesc: String get() = stringsMap["viewer3dZoomOutDesc"].orEmpty()
    val viewer3dResetCamDesc: String get() = stringsMap["viewer3dResetCamDesc"].orEmpty()

    val settingsNotifLocationHeader: String get() = stringsMap["settingsNotifLocationHeader"].orEmpty()
    val settingsNotifTimezoneLabel: String get() = stringsMap["settingsNotifTimezoneLabel"].orEmpty()
    val settingsNotifLocationLabel: String get() = stringsMap["settingsNotifLocationLabel"].orEmpty()
    val settingsNotifLocationFallback: String get() = stringsMap["settingsNotifLocationFallback"].orEmpty()
    val settingsNotifSyncLocationBtn: String get() = stringsMap["settingsNotifSyncLocationBtn"].orEmpty()
    val settingsNotifSyncingText: String get() = stringsMap["settingsNotifSyncingText"].orEmpty()
    val settingsNotifSyncSuccessFmt: String get() = stringsMap["settingsNotifSyncSuccessFmt"].orEmpty()
    val settingsNotifReminderTimeLabel: String get() = stringsMap["settingsNotifReminderTimeLabel"].orEmpty()
    val settingsNotifNextScheduledLabel: String get() = stringsMap["settingsNotifNextScheduledLabel"].orEmpty()
    val settingsNotifLastDeliveryLabel: String get() = stringsMap["settingsNotifLastDeliveryLabel"].orEmpty()
    val settingsNotifTestButton: String get() = stringsMap["settingsNotifTestButton"].orEmpty()
    val settingsNotifTestSentSnack: String get() = stringsMap["settingsNotifTestSentSnack"].orEmpty()
    val settingsNotifTestPermSnack: String get() = stringsMap["settingsNotifTestPermSnack"].orEmpty()
    val settingsNotifDaytimeRuleNote: String get() = stringsMap["settingsNotifDaytimeRuleNote"].orEmpty()

    // Administracao, Moderacao e Controlo do Sistema
    val navAdmin: String get() = stringsMap["navAdmin"].orEmpty()
    val navAdminSub: String get() = stringsMap["navAdminSub"].orEmpty()
    val settingsAdminSecTitle: String get() = stringsMap["settingsAdminSecTitle"].orEmpty()
    val settingsAdminSecSub: String get() = stringsMap["settingsAdminSecSub"].orEmpty()
    val settingsAdminOpenButton: String get() = stringsMap["settingsAdminOpenButton"].orEmpty()
    val adminTitle: String get() = stringsMap["adminTitle"].orEmpty()
    val adminSubtitle: String get() = stringsMap["adminSubtitle"].orEmpty()
    val adminAccessDeniedTitle: String get() = stringsMap["adminAccessDeniedTitle"].orEmpty()
    val adminAccessDeniedBody: String get() = stringsMap["adminAccessDeniedBody"].orEmpty()
    val adminBackHomeButton: String get() = stringsMap["adminBackHomeButton"].orEmpty()
    val adminTabUsers: String get() = stringsMap["adminTabUsers"].orEmpty()
    val adminTabAdmins: String get() = stringsMap["adminTabAdmins"].orEmpty()
    val adminTabSystem: String get() = stringsMap["adminTabSystem"].orEmpty()
    val adminTabLogs: String get() = stringsMap["adminTabLogs"].orEmpty()
    val adminTabReports: String get() = stringsMap["adminTabReports"].orEmpty()
    val adminSearchHint: String get() = stringsMap["adminSearchHint"].orEmpty()
    val adminFilterAll: String get() = stringsMap["adminFilterAll"].orEmpty()
    val adminFilterActive: String get() = stringsMap["adminFilterActive"].orEmpty()
    val adminFilterBanned: String get() = stringsMap["adminFilterBanned"].orEmpty()
    val adminFilterAdmins: String get() = stringsMap["adminFilterAdmins"].orEmpty()
    val adminSelectAll: String get() = stringsMap["adminSelectAll"].orEmpty()
    val adminClearSelection: String get() = stringsMap["adminClearSelection"].orEmpty()
    val adminSelectedCountFmt: String get() = stringsMap["adminSelectedCountFmt"].orEmpty()
    val adminActionBan: String get() = stringsMap["adminActionBan"].orEmpty()
    val adminActionUnban: String get() = stringsMap["adminActionUnban"].orEmpty()
    val adminActionClearData: String get() = stringsMap["adminActionClearData"].orEmpty()
    val adminActionDeleteAccount: String get() = stringsMap["adminActionDeleteAccount"].orEmpty()
    val adminActionAdjustScore: String get() = stringsMap["adminActionAdjustScore"].orEmpty()
    val adminBanBadge: String get() = stringsMap["adminBanBadge"].orEmpty()
    val adminRoleBadge: String get() = stringsMap["adminRoleBadge"].orEmpty()
    val adminActiveBadge: String get() = stringsMap["adminActiveBadge"].orEmpty()
    val adminBanReasonLabel: String get() = stringsMap["adminBanReasonLabel"].orEmpty()
    val adminBanReasonPlaceholder: String get() = stringsMap["adminBanReasonPlaceholder"].orEmpty()
    val adminConfirmBanTitle: String get() = stringsMap["adminConfirmBanTitle"].orEmpty()
    val adminConfirmBanBodyFmt: String get() = stringsMap["adminConfirmBanBodyFmt"].orEmpty()
    val adminConfirmClearTitle: String get() = stringsMap["adminConfirmClearTitle"].orEmpty()
    val adminConfirmClearBodyFmt: String get() = stringsMap["adminConfirmClearBodyFmt"].orEmpty()
    val adminConfirmDeleteStep1Title: String get() = stringsMap["adminConfirmDeleteStep1Title"].orEmpty()
    val adminConfirmDeleteStep1BodyFmt: String get() = stringsMap["adminConfirmDeleteStep1BodyFmt"].orEmpty()
    val adminConfirmDeleteStep2Title: String get() = stringsMap["adminConfirmDeleteStep2Title"].orEmpty()
    val adminConfirmDeleteStep2Body: String get() = stringsMap["adminConfirmDeleteStep2Body"].orEmpty()
    val adminAddAdmTitle: String get() = stringsMap["adminAddAdmTitle"].orEmpty()
    val adminAddAdmSub: String get() = stringsMap["adminAddAdmSub"].orEmpty()
    val adminAddAdmEmailHint: String get() = stringsMap["adminAddAdmEmailHint"].orEmpty()
    val adminAddAdmButton: String get() = stringsMap["adminAddAdmButton"].orEmpty()
    val adminCurrentAdminsTitle: String get() = stringsMap["adminCurrentAdminsTitle"].orEmpty()
    val adminRevokeButton: String get() = stringsMap["adminRevokeButton"].orEmpty()
    val adminCannotRemoveLast: String get() = stringsMap["adminCannotRemoveLast"].orEmpty()
    val adminResetRankingTitle: String get() = stringsMap["adminResetRankingTitle"].orEmpty()
    val adminResetRankingSub: String get() = stringsMap["adminResetRankingSub"].orEmpty()
    val adminResetRankingButton: String get() = stringsMap["adminResetRankingButton"].orEmpty()
    val adminResetConfirmWordHint: String get() = stringsMap["adminResetConfirmWordHint"].orEmpty()
    val adminResetConfirmWord: String get() = stringsMap["adminResetConfirmWord"].orEmpty()
    val adminBroadcastTitle: String get() = stringsMap["adminBroadcastTitle"].orEmpty()
    val adminBroadcastTitleHint: String get() = stringsMap["adminBroadcastTitleHint"].orEmpty()
    val adminBroadcastMsgHint: String get() = stringsMap["adminBroadcastMsgHint"].orEmpty()
    val adminBroadcastSendButton: String get() = stringsMap["adminBroadcastSendButton"].orEmpty()
    val adminChatLockTitle: String get() = stringsMap["adminChatLockTitle"].orEmpty()
    val adminChatLockSub: String get() = stringsMap["adminChatLockSub"].orEmpty()
    val adminChatLockReasonHint: String get() = stringsMap["adminChatLockReasonHint"].orEmpty()
    val adminPinnedNoticeTitle: String get() = stringsMap["adminPinnedNoticeTitle"].orEmpty()
    val adminPinnedNoticeTitleHint: String get() = stringsMap["adminPinnedNoticeTitleHint"].orEmpty()
    val adminPinnedNoticeBodyHint: String get() = stringsMap["adminPinnedNoticeBodyHint"].orEmpty()
    val adminPinnedNoticeSaveBtn: String get() = stringsMap["adminPinnedNoticeSaveBtn"].orEmpty()
    val adminMaintenanceTitle: String get() = stringsMap["adminMaintenanceTitle"].orEmpty()
    val adminMaintenanceSub: String get() = stringsMap["adminMaintenanceSub"].orEmpty()
    val adminMaintenanceMsgHint: String get() = stringsMap["adminMaintenanceMsgHint"].orEmpty()
    val adminChatModeratorTitle: String get() = stringsMap["adminChatModeratorTitle"].orEmpty()
    val adminChatModeratorSub: String get() = stringsMap["adminChatModeratorSub"].orEmpty()
    val adminChatModeratorRefresh: String get() = stringsMap["adminChatModeratorRefresh"].orEmpty()
    val adminChatModeratorEmpty: String get() = stringsMap["adminChatModeratorEmpty"].orEmpty()
    val adminLogsEmpty: String get() = stringsMap["adminLogsEmpty"].orEmpty()
    val adminAdjustTitle: String get() = stringsMap["adminAdjustTitle"].orEmpty()
    val adminAdjustWeeklyPointsLabel: String get() = stringsMap["adminAdjustWeeklyPointsLabel"].orEmpty()
    val adminAdjustTotalPointsLabel: String get() = stringsMap["adminAdjustTotalPointsLabel"].orEmpty()
    val adminAdjustManualAchievements: String get() = stringsMap["adminAdjustManualAchievements"].orEmpty()
    val adminSaveChanges: String get() = stringsMap["adminSaveChanges"].orEmpty()
    val adminActionDoneSnack: String get() = stringsMap["adminActionDoneSnack"].orEmpty()
    val bannedScreenTitle: String get() = stringsMap["bannedScreenTitle"].orEmpty()
    val bannedScreenSubtitle: String get() = stringsMap["bannedScreenSubtitle"].orEmpty()
    val bannedReasonHeader: String get() = stringsMap["bannedReasonHeader"].orEmpty()
    val chatLockedBannerTitle: String get() = stringsMap["chatLockedBannerTitle"].orEmpty()
    val maintenanceBannerTitle: String get() = stringsMap["maintenanceBannerTitle"].orEmpty()
    val adminReportsTitle: String get() = stringsMap["adminReportsTitle"].orEmpty()
    val adminReportsSubtitle: String get() = stringsMap["adminReportsSubtitle"].orEmpty()
    val adminReportsRefreshBtn: String get() = stringsMap["adminReportsRefreshBtn"].orEmpty()
    val adminReportsResetAiBtn: String get() = stringsMap["adminReportsResetAiBtn"].orEmpty()
    val adminReportsEmpty: String get() = stringsMap["adminReportsEmpty"].orEmpty()
    val adminReportsEntriesToday: String get() = stringsMap["adminReportsEntriesToday"].orEmpty()
    val adminReportsEntriesWeek: String get() = stringsMap["adminReportsEntriesWeek"].orEmpty()
    val adminReportsEntriesMonth: String get() = stringsMap["adminReportsEntriesMonth"].orEmpty()
    val adminReportsEntriesYear: String get() = stringsMap["adminReportsEntriesYear"].orEmpty()
    val adminReportsAvgDaily: String get() = stringsMap["adminReportsAvgDaily"].orEmpty()
    val adminReportsAvgWeekly: String get() = stringsMap["adminReportsAvgWeekly"].orEmpty()
    val adminReportsAvgYearly: String get() = stringsMap["adminReportsAvgYearly"].orEmpty()
    val adminReportsAppOpenTime: String get() = stringsMap["adminReportsAppOpenTime"].orEmpty()
    val adminReportsWorkoutTime: String get() = stringsMap["adminReportsWorkoutTime"].orEmpty()
    val adminReportsAvgSession: String get() = stringsMap["adminReportsAvgSession"].orEmpty()
    val adminReportsPeriodBreakdownTitle: String get() = stringsMap["adminReportsPeriodBreakdownTitle"].orEmpty()
    val adminReportsPeriodMorning: String get() = stringsMap["adminReportsPeriodMorning"].orEmpty()
    val adminReportsPeriodAfternoon: String get() = stringsMap["adminReportsPeriodAfternoon"].orEmpty()
    val adminReportsPeriodEvening: String get() = stringsMap["adminReportsPeriodEvening"].orEmpty()
    val adminReportsPeriodLateNight: String get() = stringsMap["adminReportsPeriodLateNight"].orEmpty()
    val adminReportsPeakSectionTitle: String get() = stringsMap["adminReportsPeakSectionTitle"].orEmpty()
    val adminReportsPeakDay: String get() = stringsMap["adminReportsPeakDay"].orEmpty()
    val adminReportsPeakMonth: String get() = stringsMap["adminReportsPeakMonth"].orEmpty()
    val adminReportsPeakPeriod: String get() = stringsMap["adminReportsPeakPeriod"].orEmpty()
    val adminReportsMostActiveTitle: String get() = stringsMap["adminReportsMostActiveTitle"].orEmpty()
    val adminReportsLeastActiveTitle: String get() = stringsMap["adminReportsLeastActiveTitle"].orEmpty()
    val adminReportsAiTitle: String get() = stringsMap["adminReportsAiTitle"].orEmpty()
    val adminReportsAiSubtitle: String get() = stringsMap["adminReportsAiSubtitle"].orEmpty()
    val adminReportsAiHint: String get() = stringsMap["adminReportsAiHint"].orEmpty()
    val adminReportsAiSendDesc: String get() = stringsMap["adminReportsAiSendDesc"].orEmpty()
    val adminReportsAiQuickToday: String get() = stringsMap["adminReportsAiQuickToday"].orEmpty()
    val adminReportsAiQuickPeaks: String get() = stringsMap["adminReportsAiQuickPeaks"].orEmpty()
    val adminReportsAiQuickActive: String get() = stringsMap["adminReportsAiQuickActive"].orEmpty()
    val adminReportsAiQuickTimeSplit: String get() = stringsMap["adminReportsAiQuickTimeSplit"].orEmpty()
    val adminReportsWorkoutsUnit: String get() = stringsMap["adminReportsWorkoutsUnit"].orEmpty()
    val adminTabIncidents: String get() = stringsMap["adminTabIncidents"].orEmpty()
    val adminFilterStudents: String get() = stringsMap["adminFilterStudents"].orEmpty()
    val adminFilterProfessors: String get() = stringsMap["adminFilterProfessors"].orEmpty()
    val adminRoleStudentBadge: String get() = stringsMap["adminRoleStudentBadge"].orEmpty()
    val adminRoleProfessorBadge: String get() = stringsMap["adminRoleProfessorBadge"].orEmpty()
    val adminToggleRoleToProfessor: String get() = stringsMap["adminToggleRoleToProfessor"].orEmpty()
    val adminToggleRoleToStudent: String get() = stringsMap["adminToggleRoleToStudent"].orEmpty()
    val adminOverlayMenuBtn: String get() = stringsMap["adminOverlayMenuBtn"].orEmpty()
    val adminOverlayMenuTitle: String get() = stringsMap["adminOverlayMenuTitle"].orEmpty()
    val adminOverlayMenuSub: String get() = stringsMap["adminOverlayMenuSub"].orEmpty()
    val adminReportsStudentsScopeFmt: String get() = stringsMap["adminReportsStudentsScopeFmt"].orEmpty()
    val adminReportsLevelsChartTitle: String get() = stringsMap["adminReportsLevelsChartTitle"].orEmpty()
    val adminReportsLevelsChartSub: String get() = stringsMap["adminReportsLevelsChartSub"].orEmpty()
    val adminReportsPeriodsChartTitle: String get() = stringsMap["adminReportsPeriodsChartTitle"].orEmpty()
    val adminReportsPeriodsChartSub: String get() = stringsMap["adminReportsPeriodsChartSub"].orEmpty()
    val adminReportsHourlyChartTitle: String get() = stringsMap["adminReportsHourlyChartTitle"].orEmpty()
    val adminReportsHourlyChartSub: String get() = stringsMap["adminReportsHourlyChartSub"].orEmpty()
    val adminReportsEvolutionChartTitle: String get() = stringsMap["adminReportsEvolutionChartTitle"].orEmpty()
    val adminReportsEvolutionChartSub: String get() = stringsMap["adminReportsEvolutionChartSub"].orEmpty()
    val adminReportsGranularityDaily: String get() = stringsMap["adminReportsGranularityDaily"].orEmpty()
    val adminReportsGranularityWeekly: String get() = stringsMap["adminReportsGranularityWeekly"].orEmpty()
    val adminReportsGranularityMonthly: String get() = stringsMap["adminReportsGranularityMonthly"].orEmpty()
    val adminReportsGranularityYearly: String get() = stringsMap["adminReportsGranularityYearly"].orEmpty()
    val adminReportsExactTableTitle: String get() = stringsMap["adminReportsExactTableTitle"].orEmpty()
    val adminReportsLegendEntries: String get() = stringsMap["adminReportsLegendEntries"].orEmpty()
    val adminReportsLegendWorkout: String get() = stringsMap["adminReportsLegendWorkout"].orEmpty()
    val adminReportsLegendAppOpen: String get() = stringsMap["adminReportsLegendAppOpen"].orEmpty()
    val adminReportsColHour: String get() = stringsMap["adminReportsColHour"].orEmpty()
    val adminReportsColStudent: String get() = stringsMap["adminReportsColStudent"].orEmpty()
    val adminReportsColLevel: String get() = stringsMap["adminReportsColLevel"].orEmpty()
    val adminReportsColCount: String get() = stringsMap["adminReportsColCount"].orEmpty()
    val adminDenunciasTitle: String get() = stringsMap["adminDenunciasTitle"].orEmpty()
    val adminDenunciasEmpty: String get() = stringsMap["adminDenunciasEmpty"].orEmpty()
    val adminDenunciasFilterAll: String get() = stringsMap["adminDenunciasFilterAll"].orEmpty()
    val adminDenunciasFilterBugs: String get() = stringsMap["adminDenunciasFilterBugs"].orEmpty()
    val adminDenunciasFilterUsers: String get() = stringsMap["adminDenunciasFilterUsers"].orEmpty()
    val adminDenunciasFilterOpen: String get() = stringsMap["adminDenunciasFilterOpen"].orEmpty()
    val adminDenunciasFilterResolved: String get() = stringsMap["adminDenunciasFilterResolved"].orEmpty()
    val adminDenunciasTypeBug: String get() = stringsMap["adminDenunciasTypeBug"].orEmpty()
    val adminDenunciasTypeUser: String get() = stringsMap["adminDenunciasTypeUser"].orEmpty()
    val adminDenunciasStatusOpen: String get() = stringsMap["adminDenunciasStatusOpen"].orEmpty()
    val adminDenunciasStatusReview: String get() = stringsMap["adminDenunciasStatusReview"].orEmpty()
    val adminDenunciasStatusResolved: String get() = stringsMap["adminDenunciasStatusResolved"].orEmpty()
    val adminDenunciasStatusDismissed: String get() = stringsMap["adminDenunciasStatusDismissed"].orEmpty()
    val adminDenunciasReviewBtn: String get() = stringsMap["adminDenunciasReviewBtn"].orEmpty()
    val adminDenunciasReviewTitle: String get() = stringsMap["adminDenunciasReviewTitle"].orEmpty()
    val adminDenunciasNotesHint: String get() = stringsMap["adminDenunciasNotesHint"].orEmpty()
    val settingsReportBugTitle: String get() = stringsMap["settingsReportBugTitle"].orEmpty()
    val settingsReportBugSub: String get() = stringsMap["settingsReportBugSub"].orEmpty()
    val settingsReportBugBtn: String get() = stringsMap["settingsReportBugBtn"].orEmpty()
    val reportTitleHint: String get() = stringsMap["reportTitleHint"].orEmpty()
    val reportDescriptionHint: String get() = stringsMap["reportDescriptionHint"].orEmpty()
    val reportSubmitBtn: String get() = stringsMap["reportSubmitBtn"].orEmpty()
    val reportSubmittedSnack: String get() = stringsMap["reportSubmittedSnack"].orEmpty()
    val publicProfileReportUserBtn: String get() = stringsMap["publicProfileReportUserBtn"].orEmpty()
    val publicProfileReportUserTitle: String get() = stringsMap["publicProfileReportUserTitle"].orEmpty()
    val publicProfileAdminShortcutTitle: String get() = stringsMap["publicProfileAdminShortcutTitle"].orEmpty()
    val publicProfileAdminShortcutSub: String get() = stringsMap["publicProfileAdminShortcutSub"].orEmpty()
    val publicProfileAdminBanBtn: String get() = stringsMap["publicProfileAdminBanBtn"].orEmpty()
    val publicProfileAdminUnbanBtn: String get() = stringsMap["publicProfileAdminUnbanBtn"].orEmpty()
    val publicProfileAdminClearBtn: String get() = stringsMap["publicProfileAdminClearBtn"].orEmpty()
    val publicProfileAdminDeleteBtn: String get() = stringsMap["publicProfileAdminDeleteBtn"].orEmpty()
    val publicProfileAdminConfirmUnbanTitle: String get() = stringsMap["publicProfileAdminConfirmUnbanTitle"].orEmpty()
    val publicProfileAdminConfirmUnbanBody: String get() = stringsMap["publicProfileAdminConfirmUnbanBody"].orEmpty()
    val publicProfileAdminBannedSnack: String get() = stringsMap["publicProfileAdminBannedSnack"].orEmpty()
    val publicProfileAdminUnbannedSnack: String get() = stringsMap["publicProfileAdminUnbannedSnack"].orEmpty()
    val publicProfileAdminClearedSnack: String get() = stringsMap["publicProfileAdminClearedSnack"].orEmpty()
    val publicProfileAdminDeletedSnack: String get() = stringsMap["publicProfileAdminDeletedSnack"].orEmpty()
    val adminReportsSubtabAdm: String get() = stringsMap["adminReportsSubtabAdm"].orEmpty()
    val adminReportsSubtabProf: String get() = stringsMap["adminReportsSubtabProf"].orEmpty()
    val adminReportsSubtabAluno: String get() = stringsMap["adminReportsSubtabAluno"].orEmpty()
    val adminReportsWhoEnteredTitle: String get() = stringsMap["adminReportsWhoEnteredTitle"].orEmpty()
    val adminReportsUsersEnteredSummaryFmt: String get() = stringsMap["adminReportsUsersEnteredSummaryFmt"].orEmpty()
    val adminReportsLegendTitle: String get() = stringsMap["adminReportsLegendTitle"].orEmpty()
    val adminReportsLegendScaleNote: String get() = stringsMap["adminReportsLegendScaleNote"].orEmpty()
    val adminReportsStatusEntered: String get() = stringsMap["adminReportsStatusEntered"].orEmpty()
    val adminReportsStatusNotEntered: String get() = stringsMap["adminReportsStatusNotEntered"].orEmpty()
    val adminReportsTextSortedTitle: String get() = stringsMap["adminReportsTextSortedTitle"].orEmpty()
    val adminReportsStatusColumnsTitle: String get() = stringsMap["adminReportsStatusColumnsTitle"].orEmpty()
    val adminReportsEnteredStudentsTitle: String get() = stringsMap["adminReportsEnteredStudentsTitle"].orEmpty()
    val adminReportsStudentSearchHint: String get() = stringsMap["adminReportsStudentSearchHint"].orEmpty()
    val adminReportsUserProfileTitle: String get() = stringsMap["adminReportsUserProfileTitle"].orEmpty()
    val adminReportsWorkoutHistoryTitle: String get() = stringsMap["adminReportsWorkoutHistoryTitle"].orEmpty()
    val adminReportsWorkoutStatsTitle: String get() = stringsMap["adminReportsWorkoutStatsTitle"].orEmpty()
    val adminReportsStatMax: String get() = stringsMap["adminReportsStatMax"].orEmpty()
    val adminReportsStatMin: String get() = stringsMap["adminReportsStatMin"].orEmpty()
    val adminReportsStatAvg: String get() = stringsMap["adminReportsStatAvg"].orEmpty()
    val adminReportsStatFrequency: String get() = stringsMap["adminReportsStatFrequency"].orEmpty()
    val adminReportsNoWorkouts: String get() = stringsMap["adminReportsNoWorkouts"].orEmpty()
    val adminReportsLoadingProfile: String get() = stringsMap["adminReportsLoadingProfile"].orEmpty()
    val adminReportsCloseBtn: String get() = stringsMap["adminReportsCloseBtn"].orEmpty()

    val authSchoolNotice: String get() = stringsMap["authSchoolNotice"].orEmpty()
    val authEmailLabel: String get() = stringsMap["authEmailLabel"].orEmpty()
    val authEmailPlaceholder: String get() = stringsMap["authEmailPlaceholder"].orEmpty()
    val authPasswordLabel: String get() = stringsMap["authPasswordLabel"].orEmpty()
    val authPasswordPlaceholder: String get() = stringsMap["authPasswordPlaceholder"].orEmpty()
    val authShowPasswordDesc: String get() = stringsMap["authShowPasswordDesc"].orEmpty()
    val authHidePasswordDesc: String get() = stringsMap["authHidePasswordDesc"].orEmpty()
    val authUnifiedSubmitButton: String get() = stringsMap["authUnifiedSubmitButton"].orEmpty()
    val authErrNotAuthorized: String get() = stringsMap["authErrNotAuthorized"].orEmpty()
    val authErrInvalidPassword: String get() = stringsMap["authErrInvalidPassword"].orEmpty()
    val authErrWeakPassword: String get() = stringsMap["authErrWeakPassword"].orEmpty()
    val authErrEmailProviderDisabled: String get() = stringsMap["authErrEmailProviderDisabled"].orEmpty()
    val authErrAccountDisabled: String get() = stringsMap["authErrAccountDisabled"].orEmpty()
    val authErrTooManyAttempts: String get() = stringsMap["authErrTooManyAttempts"].orEmpty()
    val authErrNetwork: String get() = stringsMap["authErrNetwork"].orEmpty()
    val authErrInvalidPasswordOrGoogle: String get() = stringsMap["authErrInvalidPasswordOrGoogle"].orEmpty()
    val authForgotPasswordButton: String get() = stringsMap["authForgotPasswordButton"].orEmpty()
    val authTabSignIn: String get() = stringsMap["authTabSignIn"].orEmpty()
    val authTabCreateAccount: String get() = stringsMap["authTabCreateAccount"].orEmpty()
    val authCreateSubmitButton: String get() = stringsMap["authCreateSubmitButton"].orEmpty()
    val authErrAccountExistsUseSignIn: String get() = stringsMap["authErrAccountExistsUseSignIn"].orEmpty()
    val authErrAccountNotFoundUseCreate: String get() = stringsMap["authErrAccountNotFoundUseCreate"].orEmpty()
    val authErrorSendResetCta: String get() = stringsMap["authErrorSendResetCta"].orEmpty()
    val authResetConfirmTitle: String get() = stringsMap["authResetConfirmTitle"].orEmpty()
    val authResetConfirmBody: String get() = stringsMap["authResetConfirmBody"].orEmpty()
    val authResetEmailLabel: String get() = stringsMap["authResetEmailLabel"].orEmpty()
    val authResetConfirmSendButton: String get() = stringsMap["authResetConfirmSendButton"].orEmpty()
    val authResetSentNoticeFmt: String get() = stringsMap["authResetSentNoticeFmt"].orEmpty()
    val settingsPasswordSecTitle: String get() = stringsMap["settingsPasswordSecTitle"].orEmpty()
    val settingsPasswordSecSub: String get() = stringsMap["settingsPasswordSecSub"].orEmpty()
    val settingsChangePasswordButton: String get() = stringsMap["settingsChangePasswordButton"].orEmpty()
    val settingsForgotPasswordButton: String get() = stringsMap["settingsForgotPasswordButton"].orEmpty()
    val settingsChangePasswordDialogTitle: String get() = stringsMap["settingsChangePasswordDialogTitle"].orEmpty()
    val settingsOldPasswordLabel: String get() = stringsMap["settingsOldPasswordLabel"].orEmpty()
    val settingsNewPasswordLabel: String get() = stringsMap["settingsNewPasswordLabel"].orEmpty()
    val settingsConfirmNewPasswordLabel: String get() = stringsMap["settingsConfirmNewPasswordLabel"].orEmpty()
    val settingsChangePasswordSubmitButton: String get() = stringsMap["settingsChangePasswordSubmitButton"].orEmpty()
    val settingsPasswordChangedSnack: String get() = stringsMap["settingsPasswordChangedSnack"].orEmpty()
    val settingsErrEmptyOldPassword: String get() = stringsMap["settingsErrEmptyOldPassword"].orEmpty()
    val settingsErrInvalidOldPassword: String get() = stringsMap["settingsErrInvalidOldPassword"].orEmpty()
    val settingsErrPasswordsMismatch: String get() = stringsMap["settingsErrPasswordsMismatch"].orEmpty()
    val settingsErrPasswordSameAsOld: String get() = stringsMap["settingsErrPasswordSameAsOld"].orEmpty()
    val settingsDialogForgotPasswordLink: String get() = stringsMap["settingsDialogForgotPasswordLink"].orEmpty()

    val miniFichaTitle: String get() = stringsMap["miniFichaTitle"].orEmpty()
    val miniFichaSubtitle: String get() = stringsMap["miniFichaSubtitle"].orEmpty()
    val miniFichaFirstNameLabel: String get() = stringsMap["miniFichaFirstNameLabel"].orEmpty()
    val miniFichaLastNameLabel: String get() = stringsMap["miniFichaLastNameLabel"].orEmpty()
    val miniFichaGenderLabel: String get() = stringsMap["miniFichaGenderLabel"].orEmpty()
    val miniFichaGenderMale: String get() = stringsMap["miniFichaGenderMale"].orEmpty()
    val miniFichaGenderFemale: String get() = stringsMap["miniFichaGenderFemale"].orEmpty()
    val miniFichaGenderOther: String get() = stringsMap["miniFichaGenderOther"].orEmpty()
    val miniFichaDobLabel: String get() = stringsMap["miniFichaDobLabel"].orEmpty()
    val miniFichaDobPlaceholder: String get() = stringsMap["miniFichaDobPlaceholder"].orEmpty()
    val miniFichaAgeCalculatedFmt: String get() = stringsMap["miniFichaAgeCalculatedFmt"].orEmpty()
    val miniFichaDobInvalid: String get() = stringsMap["miniFichaDobInvalid"].orEmpty()
    val miniFichaLevelLabel: String get() = stringsMap["miniFichaLevelLabel"].orEmpty()
    val miniFichaLevelCodeI: String get() = stringsMap["miniFichaLevelCodeI"].orEmpty()
    val miniFichaLevelCodeM: String get() = stringsMap["miniFichaLevelCodeM"].orEmpty()
    val miniFichaLevelCodeA: String get() = stringsMap["miniFichaLevelCodeA"].orEmpty()
    val miniFichaWeeklyPlanLabel: String get() = stringsMap["miniFichaWeeklyPlanLabel"].orEmpty()
    val miniFichaSubmitButton: String get() = stringsMap["miniFichaSubmitButton"].orEmpty()
    val miniFichaErrFillAll: String get() = stringsMap["miniFichaErrFillAll"].orEmpty()

    val adminTabAuthorization: String get() = stringsMap["adminTabAuthorization"].orEmpty()
    val adminAuthTitle: String get() = stringsMap["adminAuthTitle"].orEmpty()
    val adminAuthSub: String get() = stringsMap["adminAuthSub"].orEmpty()
    val adminAuthEmailHint: String get() = stringsMap["adminAuthEmailHint"].orEmpty()
    val adminAuthRoleLabel: String get() = stringsMap["adminAuthRoleLabel"].orEmpty()
    val adminAuthAddBtn: String get() = stringsMap["adminAuthAddBtn"].orEmpty()
    val adminAuthListTitle: String get() = stringsMap["adminAuthListTitle"].orEmpty()
    val adminAuthEmpty: String get() = stringsMap["adminAuthEmpty"].orEmpty()
    val adminAuthStatusActive: String get() = stringsMap["adminAuthStatusActive"].orEmpty()
    val adminAuthStatusRevoked: String get() = stringsMap["adminAuthStatusRevoked"].orEmpty()
    val adminAuthToggleActivate: String get() = stringsMap["adminAuthToggleActivate"].orEmpty()
    val adminAuthToggleRevoke: String get() = stringsMap["adminAuthToggleRevoke"].orEmpty()
    val adminAuthRemoveBtn: String get() = stringsMap["adminAuthRemoveBtn"].orEmpty()
    val adminAuthBootstrapBadge: String get() = stringsMap["adminAuthBootstrapBadge"].orEmpty()
    val adminAuthErrBootstrapProtected: String get() = stringsMap["adminAuthErrBootstrapProtected"].orEmpty()

    val adminReportsBackToPanel: String get() = stringsMap["adminReportsBackToPanel"].orEmpty()
    val adminUserProfileRankFmt: String get() = stringsMap["adminUserProfileRankFmt"].orEmpty()
    val adminUserProfileNoRankAdm: String get() = stringsMap["adminUserProfileNoRankAdm"].orEmpty()
    val adminUserProfileWorkoutsCountTitleFmt: String get() = stringsMap["adminUserProfileWorkoutsCountTitleFmt"].orEmpty()
    val adminUserProfilePeriodDaily: String get() = stringsMap["adminUserProfilePeriodDaily"].orEmpty()
    val adminUserProfilePeriodWeekly: String get() = stringsMap["adminUserProfilePeriodWeekly"].orEmpty()
    val adminUserProfilePeriodMonthly: String get() = stringsMap["adminUserProfilePeriodMonthly"].orEmpty()
    val adminUserProfilePeriodAnnual: String get() = stringsMap["adminUserProfilePeriodAnnual"].orEmpty()
    val adminUserProfileWeekdayTitle: String get() = stringsMap["adminUserProfileWeekdayTitle"].orEmpty()
    val adminUserProfileFilterYear: String get() = stringsMap["adminUserProfileFilterYear"].orEmpty()
    val adminUserProfileFilterMonth: String get() = stringsMap["adminUserProfileFilterMonth"].orEmpty()
    val adminUserProfileFilterAll: String get() = stringsMap["adminUserProfileFilterAll"].orEmpty()
    val adminUserProfileTableTitle: String get() = stringsMap["adminUserProfileTableTitle"].orEmpty()
    val adminUserProfileColPeriod: String get() = stringsMap["adminUserProfileColPeriod"].orEmpty()
    val adminUserProfileColWorkouts: String get() = stringsMap["adminUserProfileColWorkouts"].orEmpty()
    val adminUserProfileColTime: String get() = stringsMap["adminUserProfileColTime"].orEmpty()
    val adminUserProfileColDiff: String get() = stringsMap["adminUserProfileColDiff"].orEmpty()
    val adminUserProfileColEntries: String get() = stringsMap["adminUserProfileColEntries"].orEmpty()
    val adminUserProfileColPoints: String get() = stringsMap["adminUserProfileColPoints"].orEmpty()
    val adminUserProfileColAppMin: String get() = stringsMap["adminUserProfileColAppMin"].orEmpty()

    val adminReportsInteractiveHint: String get() = stringsMap["adminReportsInteractiveHint"].orEmpty()
    val adminReportsLineCalloutTotal: String get() = stringsMap["adminReportsLineCalloutTotal"].orEmpty()
    val adminReportsGenderChartTitle: String get() = stringsMap["adminReportsGenderChartTitle"].orEmpty()
    val adminReportsGenderChartSub: String get() = stringsMap["adminReportsGenderChartSub"].orEmpty()
    val adminReportsGenderUndefined: String get() = stringsMap["adminReportsGenderUndefined"].orEmpty()
    val adminReportsAgeChartTitle: String get() = stringsMap["adminReportsAgeChartTitle"].orEmpty()
    val adminReportsAgeChartSub: String get() = stringsMap["adminReportsAgeChartSub"].orEmpty()
    val adminReportsWeeklyPlanChartTitle: String get() = stringsMap["adminReportsWeeklyPlanChartTitle"].orEmpty()
    val adminReportsWeeklyPlanChartSub: String get() = stringsMap["adminReportsWeeklyPlanChartSub"].orEmpty()
    val adminReportsPlanAdhering: String get() = stringsMap["adminReportsPlanAdhering"].orEmpty()
    val adminReportsPlanDemotivated: String get() = stringsMap["adminReportsPlanDemotivated"].orEmpty()

    fun formatNotifMessageTitle(senderName: String): String =
        notifNewMessageTitleFmt.replace("{name}", senderName)

    fun formatNotifFriendRequestBody(requesterName: String): String =
        notifFriendRequestBodyFmt.replace("{name}", requesterName)

    fun conquistaCategoryLabel(category: ConquistaCategoria): String = when (category) {
        ConquistaCategoria.TODAS -> conquistaCatAll
        ConquistaCategoria.SEQUENCIAS -> conquistaCatStreaks
        ConquistaCategoria.MISSOES -> conquistaCatMissions
        ConquistaCategoria.TEMPO -> conquistaCatTime
        ConquistaCategoria.SOCIAL -> conquistaCatSocial
        ConquistaCategoria.DIVERSOS -> conquistaCatMisc
    }

    fun difficultyLabel(diff: DifficultyLevel): String = when (diff) {
        DifficultyLevel.BEGINNER -> levelBeginner
        DifficultyLevel.INTERMEDIATE -> levelIntermediate
        DifficultyLevel.ADVANCED -> levelAdvanced
    }

    fun bodyAreaLabel(area: BodyArea): String = when (area) {
        BodyArea.UPPER_BODY -> areaUpper
        BodyArea.CORE -> areaCore
        BodyArea.LOWER_BODY -> areaLower
        BodyArea.FULL_BODY_SKILLS -> areaSkills
    }

    fun athleteClassLabel(cls: AthleteClass): String = when (cls) {
        AthleteClass.BRONZE -> classBronze
        AthleteClass.PRATA -> classPrata
        AthleteClass.OURO -> classOuro
        AthleteClass.PLATINA -> classPlatina
        AthleteClass.ESMERALDA -> classEsmeralda
        AthleteClass.DIAMANTE -> classDiamante
    }

    fun equipmentShortLabel(eq: Equipment): String = when (eq) {
        Equipment.BARRA_175 -> eqShort175
        Equipment.BARRA_225 -> eqShort225
        Equipment.PARALELAS_1M -> eqShortParallels
        Equipment.BANCO_ABDOMINAIS -> eqShortBench
        Equipment.SOLO -> eqShortFloor
    }

    fun equipmentDisplayLabel(eq: Equipment): String = when (eq) {
        Equipment.BARRA_175 -> eqDisplay175
        Equipment.BARRA_225 -> eqDisplay225
        Equipment.PARALELAS_1M -> eqDisplayParallels
        Equipment.BANCO_ABDOMINAIS -> eqDisplayBench
        Equipment.SOLO -> eqDisplayFloor
    }

    fun equipmentDescription(eq: Equipment): String = when (eq) {
        Equipment.BARRA_175 -> eqDesc175
        Equipment.BARRA_225 -> eqDesc225
        Equipment.PARALELAS_1M -> eqDescParallels
        Equipment.BANCO_ABDOMINAIS -> eqDescBench
        Equipment.SOLO -> eqDescFloor
    }

    fun formatWeeklyRankBadge(rank: Int?, weeklyPts: Int): String = when {
        weeklyPts == 0 && rank != null -> rankBadgeZeroFmt.replace("{rank}", rank.toString())
        rank != null -> rankBadgeActiveFmt.replace("{rank}", rank.toString()).replace("{pts}", weeklyPts.toString())
        else -> rankBadgeNoRankFmt.replace("{pts}", weeklyPts.toString())
    }

    fun formatClassProgressText(classPoints: Int, requiredPc: Int?, nextClass: AthleteClass?): String {
        val nextName = nextClass?.let { athleteClassLabel(it) }
        return if (nextName != null && requiredPc != null) {
            classProgressFmt
                .replace("{pc}", classPoints.toString())
                .replace("{req}", requiredPc.toString())
                .replace("{next}", nextName)
        } else {
            classMaxFmt.replace("{pc}", classPoints.toString())
        }
    }

    fun formatPlayerProgressSubtitle(
        isCompleted: Boolean,
        completedSteps: Int,
        totalSteps: Int,
        currentRound: Int,
        totalRounds: Int
    ): String = if (isCompleted) {
        playerDoneFmt
            .replace("{done}", completedSteps.toString())
            .replace("{total}", totalSteps.toString())
    } else {
        playerRoundFmt
            .replace("{round}", currentRound.toString())
            .replace("{rounds}", totalRounds.toString())
            .replace("{done}", completedSteps.toString())
            .replace("{total}", totalSteps.toString())
    }

    fun formatCompletedOutOfTotal(completed: Int, total: Int): String =
        completedOutOfTotalFmt
            .replace("{done}", completed.toString())
            .replace("{total}", total.toString())

    fun formatSaveWorkoutButton(points: Int): String =
        saveWorkoutBtnFmt.replace("{pts}", points.toString())

    fun formatStudentWorkoutsCount(count: Int): String =
        studentWorkoutsFmt.replace("{count}", count.toString())

    fun formatProfileLevelChoices(): List<String> = profileLevelChoices

    fun conquistaTitle(conquista: Conquista): String =
        conquistaTitles[conquista.id] ?: conquista.titulo

    fun conquistaDescription(conquista: Conquista): String =
        conquistaDescs[conquista.id] ?: conquista.descricao

    fun conquistaProgress(conquista: Conquista): String {
        val safeCurrent = conquista.progressoAtual.coerceAtLeast(0).coerceAtMost(conquista.meta)
        val meta = conquista.meta
        return when {
            conquista.id.startsWith("soc_top_") ->
                if (conquista.desbloqueada) conquistaUnlockedLabel else "$safeCurrent / $meta $conquistaProgressUnitPodium"
            conquista.id.startsWith("seq_") ->
                "$safeCurrent / $meta $conquistaProgressUnitDays"
            conquista.id == "div_bem_vindo" ->
                "$safeCurrent / $meta $conquistaProgressUnitAccess"
            conquista.id == "div_primeiros_passos" ||
                conquista.id == "div_salto_nivel" ||
                conquista.id == "div_forca_bruta" ||
                conquista.id == "mis_recuperacao_inteligente" ->
                "$safeCurrent / $meta $conquistaProgressUnitWorkouts"
            conquista.id == "div_versatil" ->
                "$safeCurrent / $meta $conquistaProgressUnitLevels"
            conquista.id == "div_mestre" ->
                "$safeCurrent / $meta $conquistaProgressUnitAchievements"
            conquista.id == "soc_parceiro_treino" ||
                conquista.id == "soc_equipa_parque" ->
                "$safeCurrent / $meta $conquistaProgressUnitFriends"
            conquista.id == "soc_incentivador" ->
                "$safeCurrent / $meta $conquistaProgressUnitMessages"
            conquista.id.startsWith("mis_") ->
                "$safeCurrent / $meta $conquistaProgressUnitMissions"
            conquista.id.startsWith("tmp_") ->
                "$safeCurrent / $meta $conquistaProgressUnitMin"
            else -> "$safeCurrent / $meta"
        }
    }
}

internal fun buildAppStrings(
    language: AppLanguage,
    weekDays: List<String>,
    coachQuickPrompts: List<QuickPromptPreset>,
    profileLevelChoices: List<String>,
    conquistaTitles: Map<String, String>,
    conquistaDescs: Map<String, String>,
    entriesBlock: MutableMap<String, String>.() -> Unit
): AppStrings = AppStrings(
    language = language,
    stringsMap = buildMap(entriesBlock),
    weekDays = weekDays,
    coachQuickPrompts = coachQuickPrompts,
    profileLevelChoices = profileLevelChoices,
    conquistaTitles = conquistaTitles,
    conquistaDescs = conquistaDescs
)

fun stringsFor(language: AppLanguage): AppStrings = when (language.code.substringBefore('-').lowercase()) {
    "pt" -> ptStrings(AppLanguage.PT)
    "en" -> enStrings(AppLanguage.EN)
    "es" -> esStrings(AppLanguage.ES)
    "fr" -> frStrings(AppLanguage.FR)
    "uk", "ua" -> ukStrings(AppLanguage.UK)
    "ru" -> ruStrings(AppLanguage.RU)
    else -> ptStrings(AppLanguage.PT)
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PT }
val LocalAppStrings = staticCompositionLocalOf { ptStrings(AppLanguage.PT) }
