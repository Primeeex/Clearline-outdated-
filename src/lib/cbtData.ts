import { AchievementDefinition, CbtLesson, HealthMilestone, MicroChallenge } from './types';

export const HEALTH_MILESTONES: HealthMilestone[] = [
  {
    id: 'm_20m',
    title: 'Heart Rate & Blood Pressure Drop',
    timeframeLabel: '20 Minutes',
    durationSeconds: 20 * 60,
    summary: 'Elevated pulse and peripheral blood pressure begin returning toward resting baseline.',
    scienceNote:
      'Nicotine stimulates adrenal epinephrine release, constricting peripheral vessels and accelerating pulse. Within 20 minutes of stopping, acute sympathetic stimulation starts easing.',
    sourceCitation: 'WHO / American Heart Association',
  },
  {
    id: 'm_8h',
    title: 'Carbon Monoxide Levels Halve',
    timeframeLabel: '8 Hours',
    durationSeconds: 8 * 3600,
    summary: 'Blood carbon monoxide drops by half and oxygen saturation climbs back toward normal.',
    scienceNote:
      'Carbon monoxide binds hemoglobin ~200x more tightly than oxygen. After 8 smoke-free hours, clearance frees hemoglobin sites so tissues receive healthier oxygen delivery.',
    sourceCitation: 'CDC / NHS Tobacco Cessation',
  },
  {
    id: 'm_24h',
    title: 'Carbon Monoxide Eliminated',
    timeframeLabel: '24 Hours',
    durationSeconds: 24 * 3600,
    summary: 'Carbon monoxide is cleared from the bloodstream and acute heart attack risk starts falling.',
    scienceNote:
      'Within one full day without smoke, blood CO reaches non-smoker levels and the lungs begin mobilizing mucus and particulate debris.',
    sourceCitation: 'WHO / American Cancer Society',
  },
  {
    id: 'm_48h',
    title: 'Nicotine Cleared & Senses Sharpen',
    timeframeLabel: '48 Hours',
    durationSeconds: 48 * 3600,
    summary: 'Free nicotine leaves the body; olfactory and taste nerve endings begin regenerating.',
    scienceNote:
      'Nicotine has a biological half-life of ~2 hours. By 48 hours, circulating nicotine is eliminated and damaged chemoreceptors in the nose and tongue start recovering sensitivity.',
    sourceCitation: 'American Cancer Society',
  },
  {
    id: 'm_72h',
    title: 'Bronchial Tubes Relax & Energy Rises',
    timeframeLabel: '72 Hours',
    durationSeconds: 72 * 3600,
    summary: 'Airways relax, breathing feels deeper, and physical withdrawal begins passing its peak.',
    scienceNote:
      'Smooth muscle tone in the bronchial tree loosens once repeated airway irritation halts, lowering airflow resistance and improving oxygen exchange.',
    sourceCitation: 'CDC / American Lung Association',
  },
  {
    id: 'm_2w',
    title: 'Circulation & Exercise Tolerance Improve',
    timeframeLabel: '2 Weeks',
    durationSeconds: 14 * 86400,
    summary: 'Microvascular blood flow improves, making brisk walking and workouts noticeably easier.',
    scienceNote:
      'Endothelial function recovers steadily over the first 2 to 12 weeks, increasing peripheral perfusion and reducing exercise-induced breathlessness.',
    sourceCitation: 'WHO / Surgeon General Report',
  },
  {
    id: 'm_1m',
    title: 'Lung Cilia Regenerate',
    timeframeLabel: '1 Month',
    durationSeconds: 30 * 86400,
    summary: 'Microscopic cilia regain normal sweeping motion; coughing and shortness of breath decrease.',
    scienceNote:
      'Ciliated epithelial cells lining the bronchi recover from smoke paralysis, restoring mucociliary clearance and lowering susceptibility to lower-respiratory infections.',
    sourceCitation: 'CDC / American Cancer Society',
  },
  {
    id: 'm_3m',
    title: 'Lung Function Increases Up to 30%',
    timeframeLabel: '3 Months',
    durationSeconds: 90 * 86400,
    summary: 'Forced expiratory capacity and aerobic stamina improve substantially.',
    scienceNote:
      'Reduced airway inflammation and restored ciliary transport combine with improved vascular tone to boost measurable pulmonary efficiency.',
    sourceCitation: 'American Lung Association',
  },
  {
    id: 'm_6m',
    title: 'Lower Airway Mucus & Steadier Stress Response',
    timeframeLabel: '6 Months',
    durationSeconds: 182 * 86400,
    summary: 'Sinus congestion drops markedly and baseline stress regulation stabilizes without nicotine spikes.',
    scienceNote:
      'Nicotinic acetylcholine receptor density normalizes back toward non-smoker levels, ending the chronic mini-withdrawal cycle that mimicked anxiety.',
    sourceCitation: 'CDC / Behavioral Health Research',
  },
  {
    id: 'm_9m',
    title: 'Deep Lung Healing & Fewer Infections',
    timeframeLabel: '9 Months',
    durationSeconds: 274 * 86400,
    summary: 'Delicate airway linings have substantially healed, reducing fatigue and sinus infections.',
    scienceNote:
      'Persistent inflammation subsides across small airways, significantly decreasing chronic bronchitis symptoms and boosting everyday energy.',
    sourceCitation: 'WHO / American Cancer Society',
  },
  {
    id: 'm_1y',
    title: 'Coronary Heart Disease Risk Halved',
    timeframeLabel: '1 Year',
    durationSeconds: 365 * 86400,
    summary: 'Your excess risk of coronary heart disease is cut roughly in half compared to continuing to smoke.',
    scienceNote:
      'A full smoke-free year dramatically lowers platelet stickiness, arterial inflammation, and LDL oxidation—key drivers of coronary events.',
    sourceCitation: 'WHO / CDC',
  },
  {
    id: 'm_5y',
    title: 'Stroke Risk Matches a Non-Smoker',
    timeframeLabel: '5 Years',
    durationSeconds: 5 * 365 * 86400,
    summary: 'Arteries and blood vessels widen again; stroke risk drops to that of someone who never smoked.',
    scienceNote:
      'Five smoke-free years allow sustained cerebrovascular remodeling and cut risk of cancers of the mouth, throat, esophagus, and bladder by half.',
    sourceCitation: 'American Cancer Society / WHO',
  },
  {
    id: 'm_10y',
    title: 'Lung Cancer Mortality Risk Cut in Half',
    timeframeLabel: '10 Years',
    durationSeconds: 10 * 365 * 86400,
    summary: 'Risk of dying from lung cancer is roughly half that of a person who continues smoking.',
    scienceNote:
      'Long-term elimination of carcinogenic polycyclic aromatic hydrocarbons allows precancerous epithelial cells to be replaced by healthy tissue.',
    sourceCitation: 'CDC / American Cancer Society',
  },
  {
    id: 'm_15y',
    title: 'Heart Disease Risk Matches a Lifelong Non-Smoker',
    timeframeLabel: '15 Years',
    durationSeconds: 15 * 365 * 86400,
    summary: 'Your coronary heart disease risk is statistically comparable to someone who has never smoked.',
    scienceNote:
      'Fifteen years of tobacco abstinence marks a landmark cardiovascular milestone recognized across international epidemiological cohorts.',
    sourceCitation: 'WHO / American Heart Association',
  },
];

export const ACHIEVEMENT_DEFINITIONS: AchievementDefinition[] = [
  // Time Smoke-Free (8)
  { id: 'time_1h', title: 'First Hour Free', description: 'Stay nicotine-free for 1 full hour.', category: 'TIME_SMOKE_FREE', targetValue: 3600 },
  { id: 'time_24h', title: 'Day One Champion', description: 'Complete your first 24 hours smoke-free.', category: 'TIME_SMOKE_FREE', targetValue: 86400 },
  { id: 'time_72h', title: 'Nicotine Cleared', description: 'Pass the 72-hour physical withdrawal crest.', category: 'TIME_SMOKE_FREE', targetValue: 259200 },
  { id: 'time_7d', title: 'One Full Week', description: '7 consecutive days without smoking.', category: 'TIME_SMOKE_FREE', targetValue: 604800 },
  { id: 'time_14d', title: 'Fortnight of Clarity', description: '14 days of cleaner breathing and circulation.', category: 'TIME_SMOKE_FREE', targetValue: 1209600 },
  { id: 'time_30d', title: '30-Day Milestone', description: 'One full month smoke-free.', category: 'TIME_SMOKE_FREE', targetValue: 2592000 },
  { id: 'time_90d', title: 'Quarter-Year Strong', description: '90 days smoke-free with stronger lungs.', category: 'TIME_SMOKE_FREE', targetValue: 7776000 },
  { id: 'time_365d', title: 'One Year Free', description: '365 days smoke-free — heart risk halved.', category: 'TIME_SMOKE_FREE', targetValue: 31536000 },

  // Money Saved (6)
  { id: 'money_25', title: 'First Pocket Win', description: 'Save 25 in your local currency.', category: 'MONEY_SAVED', targetValue: 25 },
  { id: 'money_100', title: 'Century Saver', description: 'Keep 100 in your pocket instead of smoke.', category: 'MONEY_SAVED', targetValue: 100 },
  { id: 'money_250', title: 'Quarter Grand', description: 'Accumulate 250 in smoke-free savings.', category: 'MONEY_SAVED', targetValue: 250 },
  { id: 'money_500', title: 'Half-Thousand Club', description: 'Save 500 toward your wishlist goals.', category: 'MONEY_SAVED', targetValue: 500 },
  { id: 'money_1000', title: 'Four-Figure Freedom', description: 'Save 1,000 by staying smoke-free.', category: 'MONEY_SAVED', targetValue: 1000 },
  { id: 'money_2500', title: 'Financial Turning Point', description: 'Save 2,500 in cumulative smoke-free wealth.', category: 'MONEY_SAVED', targetValue: 2500 },

  // Units Avoided (6)
  { id: 'units_10', title: 'Ten Turned Down', description: 'Avoid 10 cigarettes or sessions.', category: 'UNITS_AVOIDED', targetValue: 10 },
  { id: 'units_50', title: 'Fifty Skipped', description: 'Avoid 50 units.', category: 'UNITS_AVOIDED', targetValue: 50 },
  { id: 'units_100', title: 'Hundred Unlit', description: 'Avoid 100 units.', category: 'UNITS_AVOIDED', targetValue: 100 },
  { id: 'units_500', title: 'Five Hundred Strong', description: 'Avoid 500 units.', category: 'UNITS_AVOIDED', targetValue: 500 },
  { id: 'units_1000', title: 'One Thousand Avoided', description: 'Avoid 1,000 units.', category: 'UNITS_AVOIDED', targetValue: 1000 },
  { id: 'units_5000', title: 'Five Thousand Free', description: 'Avoid 5,000 units.', category: 'UNITS_AVOIDED', targetValue: 5000 },

  // Cravings Defeated (6)
  { id: 'crave_1', title: 'First Wave Surfed', description: 'Resist your first logged craving.', category: 'CRAVINGS_DEFEATED', targetValue: 1 },
  { id: 'crave_5', title: 'Steady Under Pressure', description: 'Defeat 5 cravings.', category: 'CRAVINGS_DEFEATED', targetValue: 5 },
  { id: 'crave_15', title: 'Urge Surfer', description: 'Defeat 15 cravings.', category: 'CRAVINGS_DEFEATED', targetValue: 15 },
  { id: 'crave_30', title: 'Habit Rewirer', description: 'Defeat 30 cravings.', category: 'CRAVINGS_DEFEATED', targetValue: 30 },
  { id: 'crave_50', title: 'Calm Commander', description: 'Defeat 50 cravings.', category: 'CRAVINGS_DEFEATED', targetValue: 50 },
  { id: 'crave_100', title: 'Master of Impulse', description: 'Defeat 100 cravings.', category: 'CRAVINGS_DEFEATED', targetValue: 100 },

  // Daily Pledges (5)
  { id: 'pledge_1', title: 'Promise Kept', description: 'Complete your first daily morning pledge.', category: 'DAILY_PLEDGES', targetValue: 1 },
  { id: 'pledge_3', title: 'Three-Day Rhythm', description: 'Complete 3 daily pledges.', category: 'DAILY_PLEDGES', targetValue: 3 },
  { id: 'pledge_7', title: 'Weekly Vow', description: 'Complete 7 daily pledges.', category: 'DAILY_PLEDGES', targetValue: 7 },
  { id: 'pledge_14', title: 'Two-Week Anchor', description: 'Complete 14 daily pledges.', category: 'DAILY_PLEDGES', targetValue: 14 },
  { id: 'pledge_30', title: 'Monthly Commitment', description: 'Complete 30 daily pledges.', category: 'DAILY_PLEDGES', targetValue: 30 },

  // Mindfulness & CBT (5)
  { id: 'mind_1', title: 'Curious Mind', description: 'Complete your first CBT lesson.', category: 'MINDFULNESS', targetValue: 1 },
  { id: 'mind_5', title: 'Behavior Architect', description: 'Read 5 evidence-based CBT lessons.', category: 'MINDFULNESS', targetValue: 5 },
  { id: 'mind_10', title: 'Trigger Scholar', description: 'Read 10 CBT lessons.', category: 'MINDFULNESS', targetValue: 10 },
  { id: 'mind_20', title: 'Mindful Non-Smoker', description: 'Read 20 CBT lessons.', category: 'MINDFULNESS', targetValue: 20 },
  { id: 'mind_30', title: 'CBT Library Graduate', description: 'Read 30 CBT lessons.', category: 'MINDFULNESS', targetValue: 30 },
];

export const CBT_LESSONS: CbtLesson[] = [
  { id: 'cbt_01', title: 'The 4 Ds of Craving Mastery', category: 'Craving Skills', readTimeMinutes: 3, summary: 'Delay, Deep breathe, Drink water, Do something else.', body: 'Acute nicotine cravings peak and subside within 3 to 5 minutes whether you smoke or not. By delaying your decision for 5 minutes, taking slow exhales, drinking cold water, and occupying your hands, you starve the cue-response loop until the wave passes.', actionTip: 'Use the SOS Urge Surfing timer the next time an urge hits.' },
  { id: 'cbt_02', title: 'Nicotine Half-Life & Clearance', category: 'Neurobiology', readTimeMinutes: 3, summary: 'How fast nicotine actually leaves your bloodstream.', body: 'Nicotine has a plasma half-life of roughly 2 hours. Within 48 to 72 hours of your last cigarette or puff, almost all active nicotine has cleared your system. Every urge after day 3 is primarily psychological conditioning—not physical need.', actionTip: 'Remind yourself: physical withdrawal is temporary and measurable.' },
  { id: 'cbt_03', title: 'Dopamine Reset: Weeks 1 to 12', category: 'Neurobiology', readTimeMinutes: 4, summary: 'Why joy feels flat briefly and how natural reward rebounds.', body: 'Nicotine floods nicotinic receptors, causing the brain to upregulate receptors and blunt baseline dopamine sensitivity. Within 6 to 12 weeks of abstinence, receptor density normalizes and ordinary pleasures—music, food, exercise—feel noticeably richer.', actionTip: 'Schedule one genuinely enjoyable non-nicotine reward every day this week.' },
  { id: 'cbt_04', title: 'Urge Surfing Explained', category: 'Mindfulness', readTimeMinutes: 3, summary: 'Ride the wave instead of fighting it.', body: 'Pushing a craving away with sheer white-knuckle resistance often amplifies mental tension. Urge surfing invites you to observe the physical sensation—chest tightness, restlessness, jaw tension—with curiosity as a wave that rises, crests, and dissolves.', actionTip: 'Name where in your body you feel the craving before acting.' },
  { id: 'cbt_05', title: 'Identity Shift: "I Am a Non-Smoker"', category: 'Identity & CBT', readTimeMinutes: 3, summary: 'Why "I don\'t smoke" beats "I\'m trying to quit."', body: 'Behavioral research shows "I don\'t" frames abstinence as identity rather than deprivation. Saying "I\'m trying to quit" implies ongoing internal debate; saying "I\'m a non-smoker" closes the negotiation immediately.', actionTip: 'Practice saying "No thanks, I don\'t smoke" aloud once today.' },
  { id: 'cbt_06', title: 'Deconstructing the Morning Coffee Cue', category: 'Triggers', readTimeMinutes: 3, summary: 'Breaking the strongest paired habit loop.', body: 'Caffeine and nicotine amplify each other\'s clearance rate in the liver, making morning coffee a potent conditioned trigger. Disrupting the routine—switching cups, drinking water first, or sitting in a different chair—breaks automatic autopilot.', actionTip: 'Drink one full glass of water before your first sip of coffee.' },
  { id: 'cbt_07', title: 'Handling Social & Alcohol Triggers', category: 'Social', readTimeMinutes: 4, summary: 'Staying steady around friends who still smoke or vape.', body: 'Alcohol lowers prefrontal inhibition while heightening cue reactivity. Before a social event, decide your exit plan, alternate drinks with water, and tell one trusted friend you are staying smoke-free tonight.', actionTip: 'Keep a cold drink or mint in your dominant hand at gatherings.' },
  { id: 'cbt_08', title: 'The Extinction Burst Phenomenon', category: 'Craving Skills', readTimeMinutes: 3, summary: 'Why cravings sometimes spike right before disappearing.', body: 'When a brain realizes an old reward is not coming, it briefly fires a louder demand—an extinction burst—around days 3, 14, or 30. It is not a sign of failure; it is proof the habit pathway is weakening.', actionTip: 'Treat sudden intense cravings as evidence the addiction is losing its grip.' },
  { id: 'cbt_09', title: 'Managing Withdrawal Irritability', category: 'Emotional Health', readTimeMinutes: 3, summary: 'Calming short tempers during the first two weeks.', body: 'Temporary irritability stems from shifting acetylcholine and cortisol balance, plus lower blood sugar variability. Balanced protein snacks, short brisk walks, and slow 4-7-8 breathing restore calm rapidly.', actionTip: 'Pause for 6 seconds before replying when annoyance spikes.' },
  { id: 'cbt_10', title: 'Avoiding Post-Quit Weight Gain', category: 'Wellness', readTimeMinutes: 4, summary: 'Smart oral substitutes and metabolism stabilization.', body: 'Nicotine slightly elevates resting heart rate and blunts appetite. Keep crunchy low-calorie snacks (carrots, apples, sunflower seeds), stay hydrated, and add 15 minutes of daily walking to offset the ~100 kcal/day metabolic shift.', actionTip: 'Stock sugar-free gum or crunchy snacks where you kept packs.' },
  { id: 'cbt_11', title: 'Cognitive Distortion: "Just One"', category: 'Identity & CBT', readTimeMinutes: 3, summary: 'Why a single puff reawakens dormant receptors.', body: 'The "just one" thought is addiction\'s sharpest illusion. Even a single cigarette saturates over 80% of brain nicotinic receptors, immediately reactivating craving cascades. Zero is dramatically easier than one.', actionTip: 'Add "Not One Puff Ever" to your Personal Why card.' },
  { id: 'cbt_12', title: 'Stress Without Nicotine', category: 'Emotional Health', readTimeMinutes: 4, summary: 'The illusion that smoking relieves stress.', body: 'Smoking only relieves the stress of nicotine withdrawal—leaving baseline anxiety higher between doses. Studies show former smokers report significantly lower anxiety and depression scores within months of quitting.', actionTip: 'Replace smoke breaks with 3 minutes of outdoor fresh air and shoulder stretches.' },
  { id: 'cbt_13', title: 'The 5-4-3-2-1 Sensory Grounding Loop', category: 'Mindfulness', readTimeMinutes: 2, summary: 'Pulling your nervous system out of panic mode.', body: 'When a sudden craving feels overwhelming, recruiting your five senses shifts blood flow from the amygdala back to the prefrontal cortex. Naming concrete sights, textures, and sounds interrupts craving rumination.', actionTip: 'Run the built-in 5-4-3-2-1 Grounding tool in SOS Mode.' },
  { id: 'cbt_14', title: 'Environmental Reset: Scrubbing Cues', category: 'Triggers', readTimeMinutes: 3, summary: 'Removing visual and olfactory reminders.', body: 'Lighters, spare pods, ashtrays, and smoke-scented jackets act as silent triggers. Laundering coats, detailing your car, and discarding backup gear slashes daily cue frequency by over half.', actionTip: 'Discard or wash one smoking-associated item today.' },
  { id: 'cbt_15', title: 'Compassionate Recovery After a Slip', category: 'Relapse Prevention', readTimeMinutes: 3, summary: 'Preventing the Abstinence Violation Effect.', body: 'Guilt after a single slip often triggers "I ruined everything, might as well smoke the pack." Treating a slip as data—identifying the trigger and resuming immediately—preserves your long-term quit trajectory.', actionTip: 'Use Clearline\'s Single Slip log to analyze triggers without self-shame.' },
  { id: 'cbt_16', title: 'Hand-to-Mouth Habit Replacement', category: 'Craving Skills', readTimeMinutes: 3, summary: 'Reprogramming motor muscle memory.', body: 'Smoking involves hundreds of repetitive hand-to-mouth gestures daily. Cinnamon sticks, stress balls, fidget rings, or sipping water through a straw satisfy the motor pattern without nicotine.', actionTip: 'Keep a tactile substitute in your pocket or desk drawer.' },
  { id: 'cbt_17', title: 'Box Breathing & Vagal Tone', category: 'Mindfulness', readTimeMinutes: 3, summary: 'Why 4-4-4-4 breathing slows heart rate in 60 seconds.', body: 'Rhythmic breathing with deliberate holds stimulates the vagus nerve, shifting your autonomic state from fight-or-flight to parasympathetic rest—directly countering craving agitation.', actionTip: 'Complete 4 cycles of Box Breathing in the SOS Breathing Studio.' },
  { id: 'cbt_18', title: 'Sleep Changes After Quitting', category: 'Wellness', readTimeMinutes: 3, summary: 'Navigating vivid dreams and lighter early sleep.', body: 'During the first 1–2 weeks, sleep architecture recalibrates without nighttime nicotine dips. Cut caffeine earlier in the day—without smoke, your body processes caffeine roughly twice as slowly.', actionTip: 'Reduce afternoon caffeine by 30% during your first month smoke-free.' },
  { id: 'cbt_19', title: 'Driving Without Smoking', category: 'Triggers', readTimeMinutes: 3, summary: 'Reclaiming your commute as a fresh-air zone.', body: 'Deep-clean your car interior, add a crisp scent, and place mints where cigarettes used to sit. Switching playlists or audiobooks also breaks route-based muscle memory.', actionTip: 'Keep mints or toothpicks within easy reach in your car.' },
  { id: 'cbt_20', title: 'Vaping & High-Frequency Micro-Dosing', category: 'Neurobiology', readTimeMinutes: 4, summary: 'Why high-salt nicotine vapes create constant grazing.', body: 'Unlike cigarettes with a natural end after 5 minutes, e-cigarettes permit continuous indoor puffing, keeping dopamine receptors persistently stimulated. Clear boundaries—like leaving devices out of bedrooms—accelerate uncoupling.', actionTip: 'Notice hand-reach autopilot and place a water bottle where your vape lived.' },
  { id: 'cbt_21', title: 'After-Meal Craving Interrupts', category: 'Triggers', readTimeMinutes: 2, summary: 'Closing the meal-to-smoke bridge.', body: 'Fullness and flavor contrast historically cued a post-meal cigarette. Brushing your teeth immediately, stepping away from the table, or brewing peppermint tea creates a crisp new closing ritual.', actionTip: 'Brush your teeth or chew strong mint gum right after dinner.' },
  { id: 'cbt_22', title: 'Reframing FOMO (Fear of Missing Out)', category: 'Identity & CBT', readTimeMinutes: 3, summary: 'You are gaining freedom, not giving up a friend.', body: 'Notice how you feel watching someone step into freezing rain to satisfy a nicotine dip. You are not sacrificing pleasure—you are stepping off a treadmill that demanded constant payment.', actionTip: 'List three things you have gained since your quit timestamp.' },
  { id: 'cbt_23', title: 'HALT Check-In: Hungry, Angry, Lonely, Tired', category: 'Emotional Health', readTimeMinutes: 3, summary: 'Four physical states that masquerade as cravings.', body: 'Before assuming you want nicotine, scan HALT. Often a fierce craving is actually low blood sugar, exhaustion, or unaddressed frustration.', actionTip: 'Run a quick HALT check before logging any craving above intensity 6.' },
  { id: 'cbt_24', title: 'Building Your Accountability Circle', category: 'Social', readTimeMinutes: 3, summary: 'Why one 2-minute text can defuse a peak urge.', body: 'Social connection releases oxytocin, dampening stress hormones. Having one supportive friend saved in Clearline\'s SOS Buddy makes reaching out frictionless when willpower dips.', actionTip: 'Add a trusted friend or family member in Settings -> Emergency Contacts.' },
  { id: 'cbt_25', title: 'Compound Financial Freedom', category: 'Motivation', readTimeMinutes: 3, summary: 'Seeing what your quit money builds over 10 years.', body: 'Ten dollars a day feels small until compounded over a decade—exceeding $50,000 when invested. Visualizing concrete rewards turns invisible abstinence into tangible progress.', actionTip: 'Add one meaningful reward to your Clearline Wishlist today.' },
  { id: 'cbt_26', title: 'Dealing with Boredom Cravings', category: 'Craving Skills', readTimeMinutes: 3, summary: 'Micro-tasks that outlast a 3-minute urge.', body: 'Boredom cravings seek rapid sensory stimulation. Two minutes of Pattern Memory, tidying one surface, or stepping onto a balcony supplies clean stimulation without nicotine.', actionTip: 'Pick a 2-minute boredom breaker before evening downtime starts.' },
  { id: 'cbt_27', title: 'Understanding Smoker\'s Flu', category: 'Wellness', readTimeMinutes: 3, summary: 'Why mild coughing or throat clearing is a healing sign.', body: 'As lung cilia wake up during weeks 1–4, they sweep out years of trapped mucus. Hydration, warm tea, and steam showers assist this temporary clearing phase.', actionTip: 'Sip warm herbal tea or water if your throat feels scratchy.' },
  { id: 'cbt_28', title: 'Work Breaks Reimagined', category: 'Triggers', readTimeMinutes: 3, summary: 'Keep the break, drop the nicotine.', body: 'You still deserve 5-minute mental resets during workdays. Step outside, look at the distant horizon to relax eye strain, walk around the block, and breathe clean air.', actionTip: 'Take your usual break time—just walk a different route.' },
  { id: 'cbt_29', title: 'Long-Term Vigilance at 3 & 6 Months', category: 'Relapse Prevention', readTimeMinutes: 3, summary: 'Guarding against overconfidence when cravings fade.', body: 'Once daily cravings vanish, nostalgia can whisper that you have beaten it and can smoke casually on vacation. Stay proud and remember your Personal Why during milestone celebrations.', actionTip: 'Re-read your Personal Letter on every monthly anniversary.' },
  { id: 'cbt_30', title: 'Resonant 5.5-Second Breathing', category: 'Mindfulness', readTimeMinutes: 3, summary: 'Heart-rate variability coherence in 5 minutes.', body: 'Breathing at ~5.5 seconds in and 5.5 seconds out synchronizes heart rate variability with respiratory rhythms, lowering blood pressure and craving urgency simultaneously.', actionTip: 'Try 5.5s Resonant mode in the SOS Breathing Studio tonight.' },
  { id: 'cbt_31', title: 'Cognitive Reframing Journal', category: 'Identity & CBT', readTimeMinutes: 4, summary: 'Catch, check, and rewrite automatic craving thoughts.', body: 'Automatic thought: "I cannot get through this deadline without a smoke." Evidence check: "Nicotine does not solve the task; it steals 6 minutes and spikes my pulse." Reframe: "I handle pressure clearer with steady oxygen."', actionTip: 'Write a balanced reframe inside your next craving journal note.' },
  { id: 'cbt_32', title: 'Celebrating Clean Milestones', category: 'Motivation', readTimeMinutes: 2, summary: 'Reinforcing neural pathways with deliberate pride.', body: 'Positive reinforcement wires new habits faster than self-criticism. Every milestone card you generate and every reward you claim strengthens your non-smoker identity.', actionTip: 'Save or share your next Health Milestone Card from the Health tab.' },
];

export const MICRO_CHALLENGES: MicroChallenge[] = [
  { id: 'ch_01', title: 'Fresh Air Coat Reset', description: 'Wash a jacket, hoodie, or backpack to remove lingering smoke odor.', category: 'Environment' },
  { id: 'ch_02', title: 'Hydrate Before Caffeine', description: 'Drink a full 300ml glass of cold water before your first coffee or tea.', category: 'Routine' },
  { id: 'ch_03', title: 'Switch Your Morning Seat', description: 'Enjoy your morning drink in a different chair or room than where you smoked.', category: 'Triggers' },
  { id: 'ch_04', title: '3-Minute Breathing Check-In', description: 'Complete 3 calm cycles in Clearline\'s Guided Breathing Studio.', category: 'Mindfulness' },
  { id: 'ch_05', title: 'Pocket Mints Upgrade', description: 'Place mints, cinnamon toothpicks, or gum in the pocket that held your pack or vape.', category: 'Substitution' },
  { id: 'ch_06', title: '5-Minute Post-Meal Walk', description: 'Take a crisp 5-minute walk immediately after lunch or dinner.', category: 'Routine' },
  { id: 'ch_07', title: 'Re-Read Your Personal Why', description: 'Open your Personal Why Deck and read your letter to your future self slowly.', category: 'Motivation' },
  { id: 'ch_08', title: 'Clear One Hidden Trigger', description: 'Remove an old lighter, spare pod, or ashtray from a drawer, bag, or car.', category: 'Environment' },
  { id: 'ch_09', title: 'Send One Gratitude Text', description: 'Message a friend or supporter thanking them for cheering on your quit.', category: 'Social' },
  { id: 'ch_10', title: 'Notice One Fresh Scent', description: 'Pause outdoors and deliberately notice three distinct natural smells.', category: 'Mindfulness' },
  { id: 'ch_11', title: 'Stretch Break Swap', description: 'Take a 3-minute standing shoulder and back stretch during your afternoon slump.', category: 'Wellness' },
  { id: 'ch_12', title: 'Add a Concrete Reward', description: 'Create or review a Reward Wishlist item you will fund with smoke-free savings.', category: 'Motivation' },
  { id: 'ch_13', title: 'Taste Bud Check-In', description: 'Eat a favorite fruit or meal slowly without screens, noticing subtle flavors.', category: 'Wellness' },
  { id: 'ch_14', title: 'Read One CBT Lesson', description: 'Finish any unread lesson in the Learn tab and bookmark your favorite tip.', category: 'Learning' },
  { id: 'ch_15', title: 'Evening Teeth-Brush Signal', description: 'Brush your teeth right after dinner to signal the clean close of the evening.', category: 'Routine' },
  { id: 'ch_16', title: 'Deep-Breath Before Driving', description: 'Take three slow breaths before starting the car to reset commute autopilot.', category: 'Triggers' },
  { id: 'ch_17', title: 'Log Your Peak Energy Moment', description: 'Write a quick note about one moment today where you felt calmer or clearer.', category: 'Mindfulness' },
  { id: 'ch_18', title: 'Caffeine Trim Experiment', description: 'Swap one afternoon caffeinated drink for herbal tea or sparkling water.', category: 'Wellness' },
  { id: 'ch_19', title: 'Practice Your Non-Smoker Phrase', description: 'Say aloud: "No thanks, I don\'t smoke" so it feels natural and effortless.', category: 'Identity' },
  { id: 'ch_20', title: 'Play 1 Round of Pattern Memory', description: 'Train your distraction reflex with a quick game in the SOS Toolkit.', category: 'Craving Skills' },
  { id: 'ch_21', title: 'Back Up Your Progress', description: 'Export a local JSON backup in Settings to keep your quit history safe.', category: 'Maintenance' },
];

export const DEFAULT_TRIGGERS = [
  'Stress',
  'Coffee',
  'Alcohol',
  'After Meal',
  'Social',
  'Boredom',
  'Driving',
  'Waking Up',
  'Work',
];

export function getChallengeForDate(nowMillis: number): MicroChallenge {
  const date = new Date(nowMillis);
  const startOfYear = new Date(date.getFullYear(), 0, 0);
  const dayOfYear = Math.floor((date.getTime() - startOfYear.getTime()) / 86_400_000);
  return MICRO_CHALLENGES[Math.abs(dayOfYear) % MICRO_CHALLENGES.length];
}
