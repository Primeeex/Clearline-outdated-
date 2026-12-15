import { useMemo, useState } from 'react';
import { Bookmark, CheckCircle2, Search, X } from 'lucide-react';
import { CBT_LESSONS } from '../lib/cbtData';
import { CbtLesson, LessonProgressRecord, MicroChallenge } from '../lib/types';

interface LearnViewProps {
  lessonProgress: Record<string, LessonProgressRecord>;
  todayChallenge: MicroChallenge;
  isTodayChallengeDone: boolean;
  onToggleRead: (lessonId: string) => void;
  onToggleBookmark: (lessonId: string) => void;
  onCompleteChallenge: () => void;
}

export function LearnView({
  lessonProgress,
  todayChallenge,
  isTodayChallengeDone,
  onToggleRead,
  onToggleBookmark,
  onCompleteChallenge,
}: LearnViewProps) {
  const [query, setQuery] = useState('');
  const [onlyBookmarked, setOnlyBookmarked] = useState(false);
  const [activeLesson, setActiveLesson] = useState<CbtLesson | null>(null);

  const readCount = Object.values(lessonProgress).filter((l) => l.isRead).length;

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return CBT_LESSONS.filter((lesson) => {
      const prog = lessonProgress[lesson.id];
      const matchesBookmark = !onlyBookmarked || Boolean(prog?.isBookmarked);
      const matchesSearch =
        !q ||
        lesson.title.toLowerCase().includes(q) ||
        lesson.category.toLowerCase().includes(q) ||
        lesson.summary.toLowerCase().includes(q);
      return matchesBookmark && matchesSearch;
    });
  }, [query, onlyBookmarked, lessonProgress]);

  return (
    <div className="space-y-6">
      {/* Daily Micro-Challenge */}
      <section className="rounded-2xl bg-gradient-to-br from-slate-900 to-teal-900 p-6 text-white shadow-sm">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <p className="text-xs font-semibold text-teal-300">
              Daily Micro-Challenge · {todayChallenge.category}
            </p>
            <h1 className="mt-1 text-xl font-bold">{todayChallenge.title}</h1>
            <p className="mt-1.5 max-w-2xl text-sm text-slate-200">{todayChallenge.description}</p>
          </div>

          <div className="shrink-0">
            {isTodayChallengeDone ? (
              <div className="inline-flex min-h-[44px] items-center gap-2 rounded-xl bg-emerald-600/30 px-4 py-2 text-sm font-semibold text-emerald-200">
                <CheckCircle2 className="h-4 w-4" />
                Completed Today
              </div>
            ) : (
              <button
                type="button"
                onClick={onCompleteChallenge}
                className="min-h-[44px] rounded-xl bg-teal-400 px-5 py-2.5 text-sm font-bold text-slate-950 transition-colors hover:bg-teal-300 whitespace-nowrap"
              >
                Mark Complete
              </button>
            )}
          </div>
        </div>
      </section>

      {/* Search & Filter */}
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="relative flex-1 max-w-md">
          <Search className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <label htmlFor="cbt-search" className="sr-only">
            Search CBT lessons
          </label>
          <input
            id="cbt-search"
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search 32 offline CBT lessons..."
            className="w-full rounded-xl border border-slate-200 bg-white py-2.5 pl-10 pr-4 text-sm text-slate-900 focus:border-teal-700 focus:outline-none dark:border-slate-800 dark:bg-slate-900 dark:text-slate-100"
          />
        </div>

        <div className="flex items-center gap-3">
          <span className="font-mono-tabular text-xs text-slate-500 dark:text-slate-400">
            {readCount}/{CBT_LESSONS.length} read
          </span>
          <div className="inline-flex rounded-xl bg-slate-100 p-1 dark:bg-slate-800">
            <button
              type="button"
              onClick={() => setOnlyBookmarked(false)}
              className={`min-h-[36px] rounded-lg px-3.5 text-xs font-semibold ${
                !onlyBookmarked
                  ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                  : 'text-slate-600 dark:text-slate-400'
              }`}
            >
              All Lessons
            </button>
            <button
              type="button"
              onClick={() => setOnlyBookmarked(true)}
              className={`min-h-[36px] rounded-lg px-3.5 text-xs font-semibold ${
                onlyBookmarked
                  ? 'bg-white text-slate-900 shadow-sm dark:bg-slate-900 dark:text-slate-100'
                  : 'text-slate-600 dark:text-slate-400'
              }`}
            >
              Bookmarked
            </button>
          </div>
        </div>
      </div>

      {/* Lessons Grid */}
      {filtered.length === 0 ? (
        <div className="amoled-surface rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500 dark:border-slate-800 dark:bg-slate-900 dark:text-slate-400">
          No lessons match your current search or bookmark filter.
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {filtered.map((lesson) => {
            const prog = lessonProgress[lesson.id];
            const isRead = Boolean(prog?.isRead);
            const isBookmarked = Boolean(prog?.isBookmarked);
            return (
              <article
                key={lesson.id}
                className="amoled-surface flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-5 transition-colors hover:border-teal-600/50 dark:border-slate-800 dark:bg-slate-900"
              >
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <div className="flex flex-wrap items-center gap-1.5 text-xs text-slate-500 dark:text-slate-400">
                      <span className="font-medium text-teal-700 dark:text-teal-400">{lesson.category}</span>
                      <span aria-hidden="true">·</span>
                      <span>{lesson.readTimeMinutes} min</span>
                      {isRead && (
                        <>
                          <span aria-hidden="true">·</span>
                          <span className="font-semibold text-emerald-700 dark:text-emerald-400">Read</span>
                        </>
                      )}
                    </div>
                    <button
                      type="button"
                      onClick={() => onToggleBookmark(lesson.id)}
                      aria-label={`${isBookmarked ? 'Remove bookmark for' : 'Bookmark'} ${lesson.title}`}
                      className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-lg transition-colors ${
                        isBookmarked
                          ? 'text-teal-700 dark:text-teal-400'
                          : 'text-slate-400 hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800'
                      }`}
                    >
                      <Bookmark className={`h-4 w-4 ${isBookmarked ? 'fill-current' : ''}`} />
                    </button>
                  </div>

                  <h2 className="mt-2 text-base font-semibold text-slate-900 dark:text-slate-100">
                    {lesson.title}
                  </h2>
                  <p className="mt-1.5 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
                    {lesson.summary}
                  </p>
                </div>

                <div className="mt-4 pt-2">
                  <button
                    type="button"
                    onClick={() => setActiveLesson(lesson)}
                    className="min-h-[40px] w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs font-semibold text-slate-800 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:text-slate-200 dark:hover:bg-slate-800"
                  >
                    Read Lesson
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {/* Lesson Reader Modal */}
      {activeLesson && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
          aria-label={activeLesson.title}
        >
          <div className="amoled-surface max-h-[85vh] w-full max-w-lg overflow-y-auto rounded-2xl border border-slate-200 bg-white p-6 shadow-xl dark:border-slate-800 dark:bg-slate-900">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-xs font-semibold text-teal-700 dark:text-teal-400">
                  {activeLesson.category} · {activeLesson.readTimeMinutes} min read
                </p>
                <h3 className="mt-1 text-xl font-bold text-slate-900 dark:text-slate-100">
                  {activeLesson.title}
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setActiveLesson(null)}
                aria-label="Close lesson reader"
                className="flex min-h-[44px] min-w-[44px] shrink-0 items-center justify-center rounded-xl text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <X className="h-5 w-5" />
              </button>
            </div>

            <p className="mt-4 text-sm leading-relaxed text-slate-700 dark:text-slate-300">
              {activeLesson.body}
            </p>

            <div className="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4 dark:border-slate-800 dark:bg-slate-950">
              <p className="text-xs font-semibold text-teal-700 dark:text-teal-400">Actionable Takeaway</p>
              <p className="mt-1 text-sm text-slate-800 dark:text-slate-200">{activeLesson.actionTip}</p>
            </div>

            <div className="mt-6 flex justify-end gap-3">
              <button
                type="button"
                onClick={() => setActiveLesson(null)}
                className="min-h-[44px] rounded-xl border border-slate-200 px-4 text-sm font-medium dark:border-slate-700"
              >
                Close
              </button>
              <button
                type="button"
                onClick={() => {
                  onToggleRead(activeLesson.id);
                  setActiveLesson(null);
                }}
                className="min-h-[44px] rounded-xl bg-teal-700 px-5 text-sm font-semibold text-white hover:bg-teal-800"
              >
                {lessonProgress[activeLesson.id]?.isRead ? 'Mark Unread' : 'Mark as Read'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
