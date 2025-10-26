import http from 'k6/http';
import { check } from 'k6';
import { Rate } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const POSTS_PER_SEC = Number(__ENV.POSTS_PER_SEC || 120); // ≈10M/day
const COMMENTS_PER_SEC = Number(__ENV.COMMENTS_PER_SEC || 25); // ≈2M/day
const GETS_PER_SEC = Number(__ENV.GETS_PER_SEC || 60);
const TEST_DURATION = __ENV.TEST_DURATION || '2m';
const COMMENT_POST_IDS = (__ENV.COMMENT_POST_IDS || '').split(',').map((id) => id.trim()).filter(Boolean);

const postAccepted = new Rate('post_commands_accepted');
const commentAccepted = new Rate('comment_commands_accepted');
const postUpdateAccepted = new Rate('post_update_accepted');
const postDeleteAccepted = new Rate('post_delete_accepted');
const commentUpdateAccepted = new Rate('comment_update_accepted');
const commentDeleteAccepted = new Rate('comment_delete_accepted');
const querySuccess = new Rate('query_success');

export const options = {
  scenarios: {
    create_posts: {
      executor: 'constant-arrival-rate',
      rate: POSTS_PER_SEC,
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(POSTS_PER_SEC, 10),
      maxVUs: Math.max(POSTS_PER_SEC * 2, 50),
      exec: 'createPostCommand',
    },
    create_comments: {
      executor: 'constant-arrival-rate',
      rate: COMMENTS_PER_SEC,
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(COMMENTS_PER_SEC, 10),
      maxVUs: Math.max(COMMENTS_PER_SEC * 2, 40),
      exec: 'createCommentCommand',
      startTime: '5s',
    },
    update_posts: {
      executor: 'constant-arrival-rate',
      rate: Math.max(Math.round(POSTS_PER_SEC * 0.3), 10),
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(Math.round(POSTS_PER_SEC * 0.3), 10),
      maxVUs: Math.max(Math.round(POSTS_PER_SEC * 0.6), 30),
      exec: 'updatePostCommand',
      startTime: '15s',
    },
    delete_posts: {
      executor: 'constant-arrival-rate',
      rate: Math.max(Math.round(POSTS_PER_SEC * 0.1), 5),
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(Math.round(POSTS_PER_SEC * 0.1), 5),
      maxVUs: Math.max(Math.round(POSTS_PER_SEC * 0.2), 20),
      exec: 'deletePostCommand',
      startTime: '25s',
    },
    update_comments: {
      executor: 'constant-arrival-rate',
      rate: Math.max(Math.round(COMMENTS_PER_SEC * 0.3), 5),
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(Math.round(COMMENTS_PER_SEC * 0.3), 5),
      maxVUs: Math.max(Math.round(COMMENTS_PER_SEC * 0.6), 15),
      exec: 'updateCommentCommand',
      startTime: '35s',
    },
    delete_comments: {
      executor: 'constant-arrival-rate',
      rate: Math.max(Math.round(COMMENTS_PER_SEC * 0.1), 3),
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(Math.round(COMMENTS_PER_SEC * 0.1), 3),
      maxVUs: Math.max(Math.round(COMMENTS_PER_SEC * 0.2), 10),
      exec: 'deleteCommentCommand',
      startTime: '45s',
    },
    query_posts: {
      executor: 'constant-arrival-rate',
      rate: GETS_PER_SEC,
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(GETS_PER_SEC, 10),
      maxVUs: Math.max(GETS_PER_SEC * 2, 40),
      exec: 'listPosts',
    },
    query_comments: {
      executor: 'constant-arrival-rate',
      rate: Math.max(Math.round(GETS_PER_SEC * 0.5), 10),
      timeUnit: '1s',
      duration: TEST_DURATION,
      preAllocatedVUs: Math.max(Math.round(GETS_PER_SEC * 0.5), 10),
      maxVUs: Math.max(Math.round(GETS_PER_SEC), 30),
      exec: 'listComments',
      startTime: '10s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    post_commands_accepted: ['rate>0.98'],
    comment_commands_accepted: ['rate>0.98'],
    http_req_duration: ['p(95)<500'],
    query_success: ['rate>0.99'],
  },
};

const params = {
  headers: {
    'Content-Type': 'application/json',
  },
};

function randomTitle(prefix) {
  return `${prefix} ${Date.now()}-${__VU}-${Math.random().toString(16).slice(2, 8)}`;
}

function randomContent(prefix) {
  return `${prefix} body ${Math.random().toString(36).slice(2)}`;
}

export function createPostCommand() {
  const payload = JSON.stringify({
    title: randomTitle('Perf post'),
    content: randomContent('Content'),
  });
  const res = http.post(`${BASE_URL}/api/posts`, payload, params);
  postAccepted.add(res.status === 202);
  check(res, {
    'post accepted': (r) => r.status === 202,
  });
}

export function updatePostCommand() {
  const targetId = resolveExistingPostId();
  if (!targetId) {
    postUpdateAccepted.add(false);
    return;
  }
  const payload = JSON.stringify({
    id: targetId,
    title: randomTitle('Updated post'),
    content: randomContent('Updated content'),
    likes: Math.floor(Math.random() * 1000),
  });
  const res = http.put(`${BASE_URL}/api/posts`, payload, params);
  postUpdateAccepted.add(res.status === 202);
}

export function deletePostCommand() {
  const targetId = resolveExistingPostId();
  if (!targetId) {
    postDeleteAccepted.add(false);
    return;
  }
  const payload = JSON.stringify({ id: targetId });
  const res = http.del(`${BASE_URL}/api/posts`, payload, params);
  postDeleteAccepted.add(res.status === 202);
}

function resolvePostId() {
  if (COMMENT_POST_IDS.length > 0) {
    const index = Math.floor(Math.random() * COMMENT_POST_IDS.length);
    return COMMENT_POST_IDS[index];
  }
  const res = http.get(`${BASE_URL}/api/posts?page=0&size=10`);
  if (res.status !== 200) {
    return null;
  }
  const body = res.json();
  const content = body?.content || [];
  if (content.length === 0) {
    return null;
  }
  const randomIndex = Math.floor(Math.random() * content.length);
  return content[randomIndex].id;
}

export function createCommentCommand() {
  const postId = resolvePostId();
  if (!postId) {
    commentAccepted.add(false);
    return;
  }
  const payload = JSON.stringify({
    postId,
    content: randomContent('Comment'),
  });
  const res = http.post(`${BASE_URL}/api/comments`, payload, params);
  commentAccepted.add(res.status === 202);
  check(res, {
    'comment accepted': (r) => r.status === 202,
  });
}

export function updateCommentCommand() {
  const commentId = resolveExistingCommentId();
  if (!commentId) {
    commentUpdateAccepted.add(false);
    return;
  }
  const postId = COMMENT_POST_IDS[0] || resolvePostId();
  const payload = JSON.stringify({
    id: commentId,
    content: randomContent('Updated comment'),
    postId,
  });
  const res = http.put(`${BASE_URL}/api/comments`, payload, params);
  commentUpdateAccepted.add(res.status === 202);
}

export function deleteCommentCommand() {
  const commentId = resolveExistingCommentId();
  if (!commentId) {
    commentDeleteAccepted.add(false);
    return;
  }
  const payload = JSON.stringify({ id: commentId });
  const res = http.del(`${BASE_URL}/api/comments`, payload, params);
  commentDeleteAccepted.add(res.status === 202);
}

export function listPosts() {
  const res = http.get(`${BASE_URL}/api/posts?page=0&size=50&sort=createdAt&order=DESC`);
  querySuccess.add(res.status === 200);
  check(res, {
    'posts fetched': (r) => r.status === 200,
  });
}

export function listComments() {
  const res = http.get(`${BASE_URL}/api/comments?page=0&size=50`);
  querySuccess.add(res.status === 200);
  check(res, {
    'comments fetched': (r) => r.status === 200,
  });
}

function resolveExistingPostId() {
  const res = http.get(`${BASE_URL}/api/posts?page=0&size=50&sort=createdAt&order=DESC`);
  if (res.status !== 200) {
    return null;
  }
  const body = res.json();
  const rows = body?.content || [];
  if (rows.length === 0) {
    return null;
  }
  const index = Math.floor(Math.random() * rows.length);
  return rows[index].id;
}

function resolveExistingCommentId() {
  const res = http.get(`${BASE_URL}/api/comments?page=0&size=50`);
  if (res.status !== 200) {
    return null;
  }
  const body = res.json();
  const rows = body?.content || [];
  if (rows.length === 0) {
    return null;
  }
  const index = Math.floor(Math.random() * rows.length);
  return rows[index].id;
}
