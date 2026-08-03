<template>
  <div class="course-page">
    <CandidateNavbar />
    <main>
      <button class="back-btn" @click="router.push('/candidate/jobParse#learning-plan')">
        <span class="back-icon"><i class="fas fa-arrow-left"></i></span>
        <span class="back-copy"><b>返回学习计划</b><small>查看全部学习阶段与进度</small></span>
        <i class="fas fa-chevron-right back-chevron"></i>
      </button>

      <header class="course-head">
        <div>
          <span class="course-kicker"><i class="fas fa-graduation-cap"></i> {{ courseType }} · {{ stageName }}</span>
          <h1>{{ courseTitle }}</h1>
          <p>{{ courseDescription }}</p>
          <div class="course-tags">
            <b><i class="fab fa-bilibili"></i> B站精选课程</b>
            <b><i class="fas fa-layer-group"></i> {{ lessons.length }} 个章节</b>
            <b><i class="fas fa-award"></i> {{ passScore }} 分达标</b>
          </div>
        </div>
        <div class="head-progress">
          <div class="progress-ring" :style="{ '--progress': `${overallProgress * 3.6}deg` }">
            <div><strong>{{ overallProgress }}%</strong><span>总体进度</span></div>
          </div>
          <div><i :style="{ width: `${overallProgress}%` }"></i></div>
        </div>
      </header>

      <section class="learning-layout">
        <div class="main-column">
          <article class="video-card">
            <div class="video-section-head">
              <div><span>LEARNING RESOURCES</span><h2>推荐学习资源</h2><p>视频仅供参考，也可以通过文档、实践或已有经验完成学习</p></div>
              <b>{{ completedLessons }}/{{ lessons.length }} 已学完</b>
            </div>
            <div class="learning-hint">
              <i class="fas fa-lightbulb"></i>
              <div><b>学习方式不限</b><span>无需完整观看推荐视频。确认已经理解并能应用本节知识后，即可标记为“已掌握”。</span></div>
              <div class="learning-methods"><em>推荐视频</em><em>技术文档</em><em>动手实践</em><em>已有经验</em></div>
            </div>
            <div class="video-cover-grid">
              <a
                v-for="(lesson, index) in lessons"
                :key="lesson.title"
                :ref="element => setLessonCardRef(element, index)"
                :href="videoResults[index]?.url || lessonBilibiliUrl(lesson)"
                target="_blank"
                rel="noopener noreferrer"
                :class="[`cover-tone-${index + 1}`, { active: currentLessonIndex === index, done: lesson.done }]"
                @click="handleResourceOpen(index)"
              >
                <div class="cover-visual">
                  <img
                    v-if="videoResults[index]?.cover"
                    :src="videoResults[index].cover"
                    :alt="videoResults[index].title"
                    referrerpolicy="no-referrer"
                    @error="handleCoverError(index)"
                  >
                  <span class="cover-index">0{{ index + 1 }}</span>
                  <i v-if="!videoResults[index]?.cover" :class="lessonIcons[index]"></i>
                  <span class="cover-play"><i class="fas fa-play"></i></span>
                  <em v-if="lesson.done"><i class="fas fa-check"></i> 已学完</em>
                </div>
                <div class="cover-copy">
                  <h3>{{ videoResults[index]?.title || lesson.title }}</h3>
                  <span class="chapter-desc">{{ lesson.description }}</span>
                  <p><i class="far fa-clock"></i> {{ lesson.duration }} <b>哔哩哔哩</b></p>
                </div>
              </a>
            </div>
            <div class="video-footer">
              <div class="now-learning"><i class="fas fa-book-open-reader"></i><div><b>当前章节：{{ currentLesson.title }}</b><span>选择适合自己的方式学习，掌握后即可标记完成</span></div></div>
              <button :class="{ done: currentLesson.done }" @click="completeLesson">
                {{ currentLesson.done ? '✓ 已掌握' : '我已掌握' }}
              </button>
            </div>
          </article>

          <article class="test-card">
            <header>
              <div><span>阶段测试</span><h2>课程掌握度测试</h2><p>共 {{ questions.length }} 题，每题 20 分，达到 <b>{{ passScore }} 分</b>视为学习完成。</p></div>
              <div class="score-box"><small>历史最高</small><strong>{{ bestScore }}</strong><span>分</span></div>
            </header>

            <div v-if="!testStarted" class="test-empty">
              <i class="fas fa-clipboard-check"></i>
              <h3>{{ allLessonsDone ? '课程已学完，可以开始测试' : '请先完成全部课程章节' }}</h3>
              <p>测试通过后，该资源将在学习计划中标记为“已完成”。</p>
              <button :disabled="!allLessonsDone" @click="startTest">开始测试</button>
            </div>

            <div v-else class="questions">
              <div v-for="(question, index) in questions" :key="question.title" :class="['question', { reviewed: testSubmitted }]">
                <h3>{{ index + 1 }}. {{ question.title }}</h3>
                <label
                  v-for="(option, optionIndex) in question.options"
                  :key="option"
                  :class="answerOptionClass(question, index, optionIndex)"
                >
                  <input v-model="answers[index]" type="radio" :name="`q-${index}`" :value="optionIndex" :disabled="testSubmitted">
                  <span>{{ String.fromCharCode(65 + optionIndex) }}. {{ option }}</span>
                </label>
                <div v-if="testSubmitted" :class="['answer-feedback', { correct: answers[index] === question.answer }]">
                  <b>{{ answers[index] === question.answer ? '回答正确' : `回答错误，正确答案：${String.fromCharCode(65 + question.answer)}` }}</b>
                  <span>{{ question.explanation }}</span>
                </div>
              </div>
              <button v-if="!testSubmitted" class="submit-test" @click="submitTest">提交测试</button>
            </div>

            <div v-if="lastScore !== null" :class="['test-result', { passed: lastScore >= passScore }]">
              <i :class="lastScore >= passScore ? 'fas fa-circle-check' : 'fas fa-circle-exclamation'"></i>
              <div><h3>{{ lastScore >= passScore ? '测试通过，学习已完成' : '暂未通过，再复习一下吧' }}</h3><p>本次得分 {{ lastScore }} 分，合格分数 {{ passScore }} 分。</p></div>
              <button @click="restartTest">{{ lastScore < passScore ? '重新测试' : '再测一次' }}</button>
            </div>
          </article>
        </div>

        <aside>
          <article class="chapter-card">
            <header><div><h2>课程目录</h2><span>{{ completedLessons }}/{{ lessons.length }} 节完成</span></div><div class="mini-bar"><i :style="{ width: `${lessonProgress}%` }"></i></div></header>
            <button v-for="(lesson, index) in lessons" :key="lesson.title" :class="{ active: currentLessonIndex === index, done: lesson.done }" @click="goToLesson(index)">
              <span>{{ lesson.done ? '✓' : index + 1 }}</span>
              <div><b>{{ lesson.title }}</b><small><i class="far fa-clock"></i> {{ lesson.duration }}</small></div>
            </button>
          </article>
          <article class="rule-card">
            <h3><i class="fas fa-graduation-cap"></i> 完成规则</h3>
            <p><b>1.</b> 完成全部 {{ lessons.length }} 节网课</p>
            <p><b>2.</b> 阶段测试达到 {{ passScore }} 分</p>
            <div :class="{ complete: isCompleted }">{{ isCompleted ? '✓ 已完成学习' : '学习进行中' }}</div>
          </article>
        </aside>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';
import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { getFirstBilibiliVideo } from '@/api/candidate/learning';
import { updateCandidateLearningItem } from '@/api/candidate/match';
import { courseCatalog } from './courseCatalog';
import { courseQuestionCatalog } from './courseQuestions';

const route = useRoute();
const router = useRouter();
const courseKey = String(route.params.key || route.query.key || '0-0');
const courseMeta = JSON.parse(localStorage.getItem('candidate-course-meta') || '{}')[courseKey] || {};
const planItemId = Number(courseMeta.planItemId || courseKey);
const courseTitle = String(courseMeta.title || 'Kubernetes 核心概念与实操');
const dynamicCourse = {
  intro: courseMeta.description || `围绕“${courseTitle}”建立基础认知、核心能力与项目实践。`,
  chapters: [
    { title: `${courseTitle}基础入门`, description: `理解${courseTitle}的核心概念和应用场景。`, duration: '入门学习' },
    { title: `${courseTitle}核心知识`, description: `系统掌握${courseTitle}相关的关键知识与常用方法。`, duration: '重点学习' },
    { title: `${courseTitle}实战教程`, description: `跟随案例完成${courseTitle}的动手实践。`, duration: '实战学习' },
    { title: `${courseTitle}项目与面试`, description: `通过项目案例和常见问题巩固学习成果。`, duration: '进阶学习' },
  ],
};
const currentCourse = courseCatalog[courseTitle] || dynamicCourse;
const courseType = String(courseMeta.type || '课程');
const stageName = String(courseMeta.stage || '云原生基础补齐');
const courseDescription = String(currentCourse.intro || courseMeta.description || '围绕岗位能力要求完成体系化学习与实践。');
const passScore = 80;
const store = JSON.parse(localStorage.getItem('candidate-course-progress') || '{}');
const saved = store[courseKey] || {};

const lessons = reactive(currentCourse.chapters.map(item => ({ ...item, done: false })));
const lessonIcons = ['fas fa-compass', 'fas fa-cubes-stacked', 'fas fa-laptop-code', 'fas fa-lightbulb'];
const videoResults = reactive(lessons.map((lesson, index) => ({
  title: index === 0 ? String(courseMeta.resourceTitle || lesson.title) : lesson.title,
  cover: index === 0 ? String(courseMeta.resourceCover || '') : '',
  url: index === 0 ? String(courseMeta.resourceUrl || lessonBilibiliUrl(lesson)) : lessonBilibiliUrl(lesson),
})));
const backendProgress = Number(courseMeta.progress || 0);
const savedCompleted = Number(saved.completedLessons
  || (courseMeta.status === 'completed' ? lessons.length : Math.floor(backendProgress / 70 * lessons.length))
  || 0);
const savedLessonTitles = Array.isArray(saved.completedLessonTitles) ? saved.completedLessonTitles : [];
lessons.forEach((lesson, index) => {
  lesson.done = savedLessonTitles.length ? savedLessonTitles.includes(lesson.title) : index < savedCompleted;
});
const firstUndoneIndex = lessons.findIndex(item => !item.done);
const currentLessonIndex = ref(firstUndoneIndex === -1 ? lessons.length - 1 : firstUndoneIndex);
const testStarted = ref(false);
const testSubmitted = ref(false);
const answers = reactive({});
const bestScore = ref(Number(saved.bestScore || (courseMeta.status === 'completed' ? passScore : 0)));
const lastScore = ref(null);
const pendingWatchIndex = ref(null);
const resourceOpenedAt = ref(0);
const lessonCardRefs = ref([]);

const questions = courseQuestionCatalog[courseTitle] || courseQuestionCatalog['Kubernetes 核心概念与实操'];
const currentLesson = computed(() => lessons[currentLessonIndex.value]);
const completedLessons = computed(() => lessons.filter(item => item.done).length);
const lessonProgress = computed(() => Math.round(completedLessons.value / lessons.length * 100));
const allLessonsDone = computed(() => completedLessons.value === lessons.length);
const isCompleted = computed(() => allLessonsDone.value && bestScore.value >= passScore);
const overallProgress = computed(() => Math.round(lessonProgress.value * .7 + Math.min(bestScore.value, 100) * .3));
function lessonBilibiliUrl(lesson) {
  const keyword = `${courseTitle} ${lesson.title} 教程`;
  return `https://search.bilibili.com/all?keyword=${encodeURIComponent(keyword)}`;
}

async function loadFirstBilibiliVideos() {
  await Promise.all(lessons.map(async (lesson, index) => {
    const keyword = `${courseTitle} ${lesson.title} 教程`;
    try {
      const response = await getFirstBilibiliVideo(keyword);
      if (response?.data?.url) Object.assign(videoResults[index], response.data);
    } catch {
      // 风控或网络异常时保留精确主题搜索页，避免产生无效链接。
    }
  }));
}

onMounted(() => {
  if (!route.params.key || Object.keys(route.query).length) {
    router.replace({ name: 'CandidateCourseLearning', params: { key: courseKey } });
  }
  window.addEventListener('focus', confirmAfterResourceReturn);
  loadFirstBilibiliVideos();
});

onUnmounted(() => {
  window.removeEventListener('focus', confirmAfterResourceReturn);
});

function saveProgress() {
  const all = JSON.parse(localStorage.getItem('candidate-course-progress') || '{}');
  all[courseKey] = {
    status: isCompleted.value ? 'completed' : 'learning',
    lessonProgress: lessonProgress.value,
    completedLessons: completedLessons.value,
    completedLessonTitles: lessons.filter(item => item.done).map(item => item.title),
    bestScore: bestScore.value,
  };
  localStorage.setItem('candidate-course-progress', JSON.stringify(all));
  if (Number.isFinite(planItemId)) {
    updateCandidateLearningItem(planItemId, {
      status: isCompleted.value ? 'completed' : 'learning',
      progress: overallProgress.value,
    }).catch(() => {});
  }
}

function handleCoverError(index) {
  videoResults[index].cover = '';
}

function markLessonDone(index) {
  lessons[index].done = true;
  if (index < lessons.length - 1) currentLessonIndex.value = index + 1;
  saveProgress();
  ElMessage.success(allLessonsDone.value ? '全部章节已掌握，可以参加阶段测试' : '本节已标记为已学完');
}

function handleResourceOpen(index) {
  currentLessonIndex.value = index;
  pendingWatchIndex.value = index;
  resourceOpenedAt.value = Date.now();
}

function setLessonCardRef(element, index) {
  if (element) lessonCardRefs.value[index] = element;
}

function goToLesson(index) {
  currentLessonIndex.value = index;
  lessonCardRefs.value[index]?.scrollIntoView({
    behavior: 'smooth',
    block: 'center',
  });
}

async function confirmAfterResourceReturn() {
  const index = pendingWatchIndex.value;
  if (index === null || lessons[index]?.done || Date.now() - resourceOpenedAt.value < 1500) return;
  pendingWatchIndex.value = null;
  try {
    await ElMessageBox.confirm(
      `你是否已经看完或掌握“${lessons[index].title}”？确认后本节将显示为已学完。`,
      '完成本节学习',
      {
        confirmButtonText: '已看完，标记完成',
        cancelButtonText: '还没看完',
        type: 'success',
      }
    );
    markLessonDone(index);
  } catch {
    currentLessonIndex.value = index;
  }
}

async function completeLesson() {
  if (currentLesson.value.done) {
    currentLesson.value.done = false;
    saveProgress();
    ElMessage.info('已将本节恢复为待学习');
    return;
  }
  try {
    await ElMessageBox.confirm(
      '无需完整观看推荐视频。请确认你已通过视频、文档、实践或已有经验掌握本节内容。',
      '确认掌握本节',
      {
        confirmButtonText: '确认已掌握',
        cancelButtonText: '继续学习',
        type: 'success',
      }
    );
  } catch {
    return;
  }
  markLessonDone(currentLessonIndex.value);
}

function startTest() { testStarted.value = true; testSubmitted.value = false; lastScore.value = null; }
function restartTest() {
  Object.keys(answers).forEach(key => delete answers[key]);
  lastScore.value = null;
  testSubmitted.value = false;
  testStarted.value = true;
}
function answerOptionClass(question, questionIndex, optionIndex) {
  if (!testSubmitted.value) return '';
  if (optionIndex === question.answer) return 'correct-option';
  if (answers[questionIndex] === optionIndex) return 'wrong-option';
  return '';
}
function submitTest() {
  if (Object.keys(answers).length < questions.length) return ElMessage.warning('请完成全部题目后再提交');
  const score = questions.reduce((sum, question, index) => sum + (answers[index] === question.answer ? 20 : 0), 0);
  lastScore.value = score;
  bestScore.value = Math.max(bestScore.value, score);
  testSubmitted.value = true;
  saveProgress();
  score >= passScore ? ElMessage.success('测试通过，课程学习已完成') : ElMessage.warning('未达到 80 分，请复习后重试');
}
</script>

<style scoped>
*{box-sizing:border-box}.course-page{min-height:100vh;background:#f3f7f9;color:#173443}.course-page main{width:min(1280px,calc(100% - 40px));margin:auto;padding:24px 0 60px}.back-btn{margin-bottom:14px;color:#51727c;background:none;border:0;cursor:pointer}.course-head{display:flex;align-items:center;justify-content:space-between;padding:28px 32px;color:#fff;background:linear-gradient(120deg,#17677d,#0e8297);border-radius:16px}.course-head>div:first-child>span{font-size:12px;color:#a7eef2}.course-head h1{margin:7px 0;font-size:27px}.course-head p{margin:0;color:#d3eef0}.head-progress{width:220px;text-align:right}.head-progress strong{font-size:32px}.head-progress span{display:block;font-size:12px}.head-progress div,.mini-bar{height:7px;margin-top:8px;overflow:hidden;background:rgba(255,255,255,.25);border-radius:8px}.head-progress i,.mini-bar i{display:block;height:100%;background:#54e0c1;border-radius:8px}.learning-layout{display:grid;grid-template-columns:1fr 310px;gap:18px;margin-top:18px}.main-column{display:grid;gap:18px}.video-card,.test-card,.chapter-card,.rule-card{background:#fff;border:1px solid #dce8ea;border-radius:13px;box-shadow:0 8px 22px rgba(23,61,73,.05);overflow:hidden}.video-screen{display:grid;place-items:center;min-height:360px;padding:35px;color:#fff;text-align:center;background:radial-gradient(circle at center,#1b8091,#0b3647)}.video-brand{display:grid;place-items:center;width:72px;height:72px;background:rgba(255,255,255,.16);border:1px solid rgba(255,255,255,.35);border-radius:50%;font-size:25px}.video-screen h2{margin:18px 0 4px}.video-screen p{margin:0;color:#b9dce1}.video-footer{display:flex;justify-content:space-between;align-items:center;padding:18px 21px}.video-footer b,.video-footer span{display:block}.video-footer span{margin-top:5px;color:#7c9096;font-size:12px}.video-footer button,.test-empty button,.submit-test,.test-result button{padding:10px 16px;color:#fff;background:#0e8297;border:0;border-radius:8px;cursor:pointer}.video-footer button.done{background:#20a66a}.test-card{padding:22px}.test-card>header{display:flex;justify-content:space-between}.test-card h2{margin:5px 0}.test-card header p{color:#6f858c}.test-card header>div>span{color:#0e8297;font-size:12px;font-weight:800}.score-box{text-align:center}.score-box small,.score-box strong{display:block}.score-box strong{color:#0e8297;font-size:32px}.test-empty{padding:45px;text-align:center;background:#f7fafb;border-radius:10px}.test-empty>i{color:#0e8297;font-size:38px}.test-empty p{color:#768b91}.test-empty button:disabled{background:#b5c5c9;cursor:not-allowed}.question{padding:15px 0;border-bottom:1px solid #e4ecee}.question h3{font-size:15px}.question label{display:block;padding:8px;color:#5f747b}.question input{margin-right:8px;accent-color:#0e8297}.submit-test{margin-top:18px}.test-result{display:flex;align-items:center;gap:13px;margin-top:18px;padding:16px;color:#a46122;background:#fff5e9;border-radius:9px}.test-result.passed{color:#16825b;background:#eaf8f1}.test-result>i{font-size:25px}.test-result h3,.test-result p{margin:2px}.test-result>div{flex:1}.chapter-card header{padding:19px;border-bottom:1px solid #e3ecee}.chapter-card header>div{display:flex;justify-content:space-between}.chapter-card h2{margin:0;font-size:17px}.chapter-card header span{color:#71868d;font-size:12px}.chapter-card .mini-bar{background:#e2ecee}.chapter-card .mini-bar i{background:#20a66a}.chapter-card>button{display:flex;width:100%;gap:10px;padding:14px 16px;text-align:left;background:#fff;border:0;border-bottom:1px solid #edf2f3;cursor:pointer}.chapter-card>button.active{background:#eaf7f8}.chapter-card>button>span{display:grid;place-items:center;flex:0 0 26px;height:26px;color:#fff;background:#9bb0b5;border-radius:50%}.chapter-card>button.done>span{background:#20a66a}.chapter-card>button div{min-width:0}.chapter-card b,.chapter-card small{display:block}.chapter-card b{font-size:13px}.chapter-card small{margin-top:4px;color:#85969b}.rule-card{margin-top:14px;padding:18px}.rule-card h3{margin-top:0}.rule-card p{color:#647b82}.rule-card b{color:#0e8297}.rule-card>div{padding:10px;text-align:center;color:#8a6b2f;background:#fff5dd;border-radius:7px}.rule-card>div.complete{color:#167c59;background:#e6f7ee}@media(max-width:900px){.learning-layout{grid-template-columns:1fr}.course-head{align-items:flex-start}.head-progress{display:none}}@media(max-width:600px){.course-page main{width:calc(100% - 24px)}.course-head{padding:22px}.video-screen{min-height:260px}.video-footer{align-items:flex-start;gap:14px;flex-direction:column}.test-card>header{gap:12px}}
.video-screen>a{margin-top:20px;padding:11px 18px;color:#fff;font-size:14px;font-weight:700;text-decoration:none;background:#fb7299;border-radius:8px;box-shadow:0 8px 22px rgba(251,114,153,.25)}
.video-screen>a:hover{background:#ff85a7}
.cover-visual>img{position:absolute;inset:0;width:100%;height:100%;object-fit:cover;transition:transform .25s}.video-cover-grid>a:hover .cover-visual>img{transform:scale(1.04)}.cover-visual:has(>img)::before{z-index:1;width:auto;height:auto;inset:0;border:0;border-radius:0;background:linear-gradient(180deg,rgba(8,35,45,.05),rgba(8,35,45,.55))}.cover-visual:has(>img) .cover-index,.cover-visual:has(>img) .cover-play,.cover-visual:has(>img) em{z-index:2}.cover-visual:has(>img)::after{display:none}
.video-section-head{display:flex;align-items:flex-end;justify-content:space-between;padding:21px 22px 14px}.video-section-head span{color:#0e8297;font-size:10px;font-weight:800;letter-spacing:1.2px}.video-section-head h2{margin:4px 0;font-size:20px}.video-section-head p{margin:0;color:#7a8e94;font-size:12px}.video-section-head>b{padding:7px 10px;color:#16825b;font-size:11px;background:#e7f7ef;border-radius:18px}.video-cover-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:12px;padding:0 22px 20px}.video-cover-grid>a{min-width:0;overflow:hidden;color:#173443;text-decoration:none;background:#fff;border:2px solid transparent;border-radius:11px;box-shadow:0 7px 18px rgba(20,61,73,.1);transition:transform .2s,border-color .2s,box-shadow .2s}.video-cover-grid>a:hover{transform:translateY(-4px);box-shadow:0 12px 25px rgba(20,61,73,.16)}.video-cover-grid>a.active{border-color:#0e8297}.cover-visual{position:relative;display:grid;place-items:center;height:120px;overflow:hidden;color:#fff}.cover-visual::before,.cover-visual::after{position:absolute;content:"";border:1px solid rgba(255,255,255,.18);border-radius:50%}.cover-visual::before{width:130px;height:130px;right:-55px;top:-70px}.cover-visual::after{width:80px;height:80px;left:-35px;bottom:-40px}.cover-tone-1 .cover-visual{background:linear-gradient(135deg,#087f92,#35c4cb)}.cover-tone-2 .cover-visual{background:linear-gradient(135deg,#3159a8,#5e8fe1)}.cover-tone-3 .cover-visual{background:linear-gradient(135deg,#6350a9,#9a76d1)}.cover-tone-4 .cover-visual{background:linear-gradient(135deg,#d27442,#efa858)}.cover-visual>i{font-size:35px;filter:drop-shadow(0 5px 8px rgba(0,0,0,.16))}.cover-index{position:absolute;left:10px;top:8px;font-size:12px;font-weight:900;letter-spacing:1px}.cover-play{position:absolute;right:9px;bottom:8px;display:grid;place-items:center;width:28px;height:28px;padding-left:2px;background:rgba(255,255,255,.9);border-radius:50%;color:#0e8297;font-size:10px}.cover-visual em{position:absolute;right:8px;top:7px;padding:4px 6px;color:#fff;font-size:9px;font-style:normal;background:#20a66a;border-radius:10px}.cover-copy{padding:11px}.cover-copy h3{min-height:38px;margin:0;font-size:13px;line-height:1.45}.chapter-desc{display:-webkit-box;min-height:34px;margin-top:5px;overflow:hidden;color:#71868d;font-size:10px;line-height:1.65;-webkit-box-orient:vertical;-webkit-line-clamp:2}.cover-copy p{display:flex;align-items:center;gap:4px;margin:8px 0 0;color:#85979c;font-size:10px}.cover-copy p b{margin-left:auto;color:#fb7299}.video-cover-grid>a.done .cover-copy h3{color:#58806d}.video-cover-grid>a.done{background:#f4faf7}
@media(max-width:1100px){.video-cover-grid{grid-template-columns:repeat(2,minmax(0,1fr))}}@media(max-width:600px){.video-cover-grid{grid-template-columns:1fr}.cover-visual{height:150px}.video-section-head{align-items:flex-start;gap:10px}}

/* 课程学习页视觉升级 */
.course-page{background:
  radial-gradient(circle at 8% 3%,rgba(27,175,190,.09),transparent 25%),
  radial-gradient(circle at 92% 18%,rgba(40,108,170,.07),transparent 22%),
  #f4f8fa}
.course-page main{width:min(1380px,calc(100% - 48px));padding:26px 0 72px}
.back-btn{display:inline-flex;align-items:center;gap:12px;min-width:252px;margin-bottom:18px;padding:10px 13px 10px 10px;color:#214955;text-align:left;background:#fff;border:1px solid #d3e6e9;border-radius:13px;box-shadow:0 7px 20px rgba(25,75,87,.09);transition:transform .2s,border-color .2s,box-shadow .2s}
.back-icon{display:grid;place-items:center;flex:0 0 40px;height:40px;color:#fff;background:linear-gradient(135deg,#0a7187,#13a2aa);border-radius:10px;box-shadow:0 6px 14px rgba(10,126,143,.22);transition:transform .2s}
.back-copy{display:flex;flex:1;flex-direction:column;gap:3px}
.back-copy b{font-size:14px}
.back-copy small{color:#7a9197;font-size:10px}
.back-chevron{color:#9cb1b6;font-size:10px;transition:transform .2s,color .2s}
.back-btn:hover{color:#087f92;border-color:#8ed0d7;box-shadow:0 10px 25px rgba(18,111,126,.14);transform:translateY(-2px)}
.back-btn:hover .back-icon{transform:translateX(-2px)}
.back-btn:hover .back-chevron{color:#0b8da0;transform:translateX(2px)}
.course-head{position:relative;min-height:230px;padding:38px 45px;overflow:hidden;background:linear-gradient(125deg,#075d72 0%,#0a8294 58%,#18a4aa 100%);border:1px solid rgba(255,255,255,.25);border-radius:22px;box-shadow:0 18px 45px rgba(18,92,108,.18)}
.course-head::before,.course-head::after{position:absolute;content:"";border:1px solid rgba(255,255,255,.12);border-radius:50%}
.course-head::before{width:330px;height:330px;right:-80px;top:-190px}
.course-head::after{width:210px;height:210px;right:180px;bottom:-170px}
.course-head>div{position:relative;z-index:1}
.course-head>div:first-child{max-width:800px}
.course-head .course-kicker{display:inline-flex;align-items:center;gap:7px;padding:7px 11px;color:#d7fbff;font-size:12px;font-weight:700;background:rgba(255,255,255,.11);border:1px solid rgba(255,255,255,.16);border-radius:20px}
.course-head h1{margin:16px 0 10px;font-size:34px;letter-spacing:.2px}
.course-head p{max-width:760px;color:#d8f0f2;font-size:15px;line-height:1.8}
.course-tags{display:flex;flex-wrap:wrap;gap:10px;margin-top:20px}
.course-tags b{display:inline-flex;align-items:center;gap:6px;padding:7px 10px;color:#dff8fa;font-size:11px;font-weight:500;background:rgba(5,57,70,.25);border-radius:7px}
.head-progress{display:flex;flex-direction:column;align-items:center;width:190px;text-align:center}
.progress-ring{position:relative;display:grid;place-items:center;width:122px;height:122px;background:conic-gradient(#65ead0 var(--progress),rgba(255,255,255,.17) 0);border-radius:50%;box-shadow:0 10px 30px rgba(0,45,56,.18)}
.progress-ring::before{position:absolute;width:96px;height:96px;content:"";background:#0b7789;border-radius:50%}
.progress-ring>div{position:relative;z-index:1}
.progress-ring strong{display:block;font-size:27px}
.progress-ring span{margin-top:2px;color:#bfe8eb;font-size:11px}
.head-progress>div:last-child{width:145px;height:5px;margin-top:14px}
.learning-layout{grid-template-columns:minmax(0,1fr) 292px;gap:22px;margin-top:22px}
.main-column{gap:22px}
.video-card,.test-card,.chapter-card,.rule-card{border-color:#deeaed;border-radius:17px;box-shadow:0 12px 35px rgba(28,69,79,.065)}
.video-section-head{padding:26px 28px 20px;border-bottom:1px solid #edf3f4}
.video-section-head span{font-size:11px;letter-spacing:1.8px}
.video-section-head h2{margin:5px 0 4px;font-size:24px}
.video-section-head p{font-size:13px}
.video-section-head>b{padding:8px 13px;font-size:12px}
.learning-hint{display:flex;align-items:center;gap:12px;margin:20px 28px 0;padding:14px 16px;color:#315861;background:linear-gradient(90deg,#eaf8f6,#f3fafb);border:1px solid #d6ece9;border-radius:11px}
.learning-hint>i{display:grid;place-items:center;flex:0 0 34px;height:34px;color:#0d8b89;background:#fff;border-radius:9px;box-shadow:0 5px 12px rgba(15,124,126,.1)}
.learning-hint>div:nth-child(2){flex:1}
.learning-hint b,.learning-hint span{display:block}
.learning-hint b{font-size:13px}
.learning-hint span{margin-top:3px;color:#71878c;font-size:11px}
.learning-methods{display:flex;flex-wrap:wrap;justify-content:flex-end;gap:5px}
.learning-methods em{padding:4px 7px;color:#168178;font-size:10px;font-style:normal;background:#fff;border:1px solid #d7ece8;border-radius:12px}
.video-cover-grid{grid-template-columns:repeat(2,minmax(0,1fr));gap:18px;padding:22px 28px 28px}
.video-cover-grid>a{border-width:1px;border-color:#e1ebed;border-radius:14px;box-shadow:0 8px 22px rgba(25,66,76,.08)}
.video-cover-grid>a:hover{border-color:#91d5dc;transform:translateY(-5px);box-shadow:0 15px 30px rgba(25,90,102,.14)}
.video-cover-grid>a.active{border-color:#0c93a5;box-shadow:0 0 0 2px rgba(12,147,165,.09),0 14px 30px rgba(25,90,102,.13)}
.cover-visual{height:auto;aspect-ratio:16/9}
.cover-visual>img{filter:saturate(.92) contrast(1.02)}
.cover-visual:has(>img)::before{background:linear-gradient(180deg,rgba(5,28,35,.01),rgba(5,28,35,.56))}
.cover-index{left:14px;top:12px;font-size:14px;text-shadow:0 2px 8px rgba(0,0,0,.35)}
.cover-play{right:14px;bottom:13px;width:36px;height:36px;font-size:12px;box-shadow:0 5px 15px rgba(0,0,0,.18)}
.cover-copy{padding:15px 16px 14px}
.cover-copy h3{min-height:auto;font-size:16px;line-height:1.45}
.chapter-desc{min-height:42px;margin-top:7px;color:#73878d;font-size:12px;line-height:1.7}
.cover-copy p{padding-top:10px;margin-top:10px;font-size:11px;border-top:1px solid #edf2f3}
.video-footer{padding:19px 28px;background:#f8fbfc;border-top:1px solid #e6eef0}
.now-learning{display:flex;align-items:center;gap:12px}
.now-learning>i{color:#0e8fa2;font-size:27px}
.video-footer b{font-size:14px}
.video-footer button{min-width:110px;padding:12px 18px;font-weight:700;border-radius:9px;box-shadow:0 8px 18px rgba(14,130,151,.18)}
.test-card{padding:28px}
.test-card h2{font-size:23px}
.learning-layout>aside{position:sticky;top:88px;align-self:start;max-height:calc(100vh - 106px);padding-right:4px;overflow-y:auto;scrollbar-width:thin;scrollbar-color:#bfd4d8 transparent}
.learning-layout>aside::-webkit-scrollbar{width:5px}
.learning-layout>aside::-webkit-scrollbar-thumb{background:#bfd4d8;border-radius:8px}
.chapter-card{position:static}
.chapter-card header{padding:21px 19px}
.chapter-card h2{font-size:18px}
.chapter-card>button{gap:12px;padding:16px 17px}
.chapter-card>button:hover{background:#f4fafb}
.chapter-card b{font-size:13px;line-height:1.45}
.rule-card{padding:20px}
@media(max-width:900px){
  .course-page main{width:calc(100% - 30px)}
  .course-head{min-height:auto;padding:30px}
  .course-head h1{font-size:29px}
  .learning-layout{grid-template-columns:1fr}
  .learning-layout>aside{position:static;max-height:none;padding-right:0;overflow:visible}
  .chapter-card{position:static}
}
@media(max-width:650px){
  .course-page main{width:calc(100% - 20px);padding-top:15px}
  .course-head{padding:25px 22px;border-radius:16px}
  .course-head h1{font-size:25px}
  .course-head p{font-size:13px}
  .course-tags{gap:6px}
  .video-section-head{align-items:flex-start;padding:21px 18px}
  .learning-hint{align-items:flex-start;margin:16px 18px 0}
  .learning-methods{display:none}
  .video-cover-grid{grid-template-columns:1fr;padding:18px}
  .cover-visual{height:auto;aspect-ratio:16/9}
  .video-footer{padding:17px 18px}
}
.question label{border:1px solid transparent;border-radius:7px}
.question label.correct-option{color:#147652;background:#ebf8f1;border-color:#bde5d1}
.question label.wrong-option{color:#a64141;background:#fff0f0;border-color:#f0c7c7}
.answer-feedback{display:flex;flex-direction:column;gap:4px;margin-top:9px;padding:11px 13px;color:#9c4d30;font-size:12px;line-height:1.55;background:#fff4ed;border-left:3px solid #e28a65;border-radius:6px}
.answer-feedback.correct{color:#187252;background:#ecf8f2;border-left-color:#30a875}
.answer-feedback span{color:#647b82}
</style>
