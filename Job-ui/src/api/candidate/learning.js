import request from '@/utils/request';

export function getFirstBilibiliVideo(keyword) {
  return request({
    url: '/candidate/learning/bilibili/first',
    method: 'get',
    params: { keyword },
    silent: true,
  });
}
