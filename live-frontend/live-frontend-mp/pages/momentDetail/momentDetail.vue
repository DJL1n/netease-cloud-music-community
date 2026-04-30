<template>
	<view class="detail-container">
		<view class="detail-root">
			<view class="moment-header">
				<moment :moment="moment" momentPageType="DETAIL" v-if="moment && moment.id" />
			</view>

			<view class="tab-section">
				<view class="tab-nav-bar">
					<view 
						v-for="(item, index) in tabTabs" 
						:key="index"
						class="tab-item" 
						:class="{ 'active': curTabIndex === index }"
						@click="updateCurTabIndex(index)"
					>
						<text class="tab-label">{{item.name}}</text>
						<text class="tab-count">{{item.count}}</text>
						<view class="tab-line" v-if="curTabIndex === index"></view>
					</view>
				</view>
			</view>

			<swiper class="content-swiper" :current="curTabIndex" @change="handleSwiperChange">
				<swiper-item>
					<scroll-view scroll-y class="sub-scroll-view" @scrolltolower="loadMoreData">
						<commentList :commentList="commentInfo.list" :parentId="0" title="最新评论"></commentList>
						<view class="load-status">{{getLoadStatus(commentInfo)}}</view>
					</scroll-view>
				</swiper-item>

				<swiper-item>
					<scroll-view scroll-y class="sub-scroll-view" @scrolltolower="loadMoreData">
						<momentDetailRepost v-for="(item, index) in repostInfo.list" :key="index" :repostUser="item" />
						<view class="load-status">{{getLoadStatus(repostInfo)}}</view>
					</scroll-view>
				</swiper-item>

				<swiper-item>
					<scroll-view scroll-y class="sub-scroll-view" @scrolltolower="loadMoreData">
						<momentDetailLike v-for="(item, index) in likeInfo.list" :key="index" :likeUser="item" />
						<view class="load-status">{{getLoadStatus(likeInfo)}}</view>
					</scroll-view>
				</swiper-item>
			</swiper>
		</view>

		<publishComment :parentComment="parentComment" :momentId="moment.id" />
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';
	import moment from '../../components/moment/moment.vue';
	import commentList from '../../components/commentList/commentList.vue';
	import publishComment from '../../components/publishComment/publishComment.vue';
	import momentDetailRepost from '../../components/momentDetailRepost/momentDetailRepost.vue';
	import momentDetailLike from '../../components/momentDetailLike/momentDetailLike.vue';

	export default {
		components: { moment, commentList, publishComment, momentDetailRepost, momentDetailLike },
		data() {
			return {
				curTabIndex: 0,
				parentComment: null,
				momentId: 0,
				moment: {},
				// 统一数据结构
				commentInfo: { list: [], pageNo: 1, pageSize: 15, finished: false, loading: false },
				repostInfo: { list: [], pageNo: 1, pageSize: 15, finished: false, loading: false },
				likeInfo: { list: [], pageNo: 1, pageSize: 15, finished: false, loading: false }
			}
		},
		computed: {
			tabTabs() {
				return [
					{ name: '评论', count: this.moment.commentCount || 0 },
					{ name: '转发', count: this.moment.repostCount || 0 },
					{ name: '赞', count: this.moment.likeCount || 0 }
				]
			}
		},
		async onLoad(options) {
			this.momentId = options.momentId;
			await this.initPage();
			this.registerEvents();
		},
		onUnload() {
			// 必须销毁全局监听，防止重复触发
			uni.$off(['goToReplyComment', 'afterPublishComment', 'updateCommentLikeCount', 'updateCommentHasLiked', 'updateMomentHasFollowed']);
		},
		methods: {
			async initPage() {
				uni.showLoading({ title: '加载中...' });
				let [res] = await httpUtils.postJson("/moment/getMomentDetail", { momentId: this.momentId });
				if (res && res.body) {
					this.moment = res.body;
					// 初始加载第一页数据
					this.loadMoreData();
				}
				uni.hideLoading();
			},
			
			async loadMoreData() {
				const infos = [this.commentInfo, this.repostInfo, this.likeInfo];
				const info = infos[this.curTabIndex];
				
				if (info.finished || info.loading) return;
				
				info.loading = true;
				let res;
				
				if (this.curTabIndex === 0) {
					[res] = await httpUtils.postJson("/comment/queryMomentComment", {
						momentId: this.momentId, parentId: 0, pageNo: info.pageNo, pageSize: info.pageSize
					});
				} else if (this.curTabIndex === 1) {
					[res] = await httpUtils.postJson("/repost/queryRepostUser", {
						repostMomentId: this.momentId, pageNo: info.pageNo, pageSize: info.pageSize
					});
				} else {
					[res] = await httpUtils.postJson("/like/queryLikeUser", {
						targetType: "MOMENT", targetId: this.momentId, pageNo: info.pageNo, pageSize: info.pageSize
					});
				}

				if (res && res.body) {
					info.list = info.list.concat(res.body);
					if (res.body.length < info.pageSize) info.finished = true;
					info.pageNo++;
				}
				info.loading = false;
			},

			handleSwiperChange(e) {
				this.curTabIndex = e.detail.current;
				// 切换时如果对应列表为空且未加载完，自动触发一次加载
				const target = [this.commentInfo, this.repostInfo, this.likeInfo][this.curTabIndex];
				if (target.list.length === 0 && !target.finished) {
					this.loadMoreData();
				}
			},

			updateCurTabIndex(index) {
				this.curTabIndex = index;
			},

			getLoadStatus(info) {
				if (info.loading) return '加载中...';
				if (info.finished) return info.list.length > 0 ? '— 已显示全部内容 —' : '暂无数据';
				return '';
			},

			registerEvents() {
				uni.$on('goToReplyComment', comment => { this.parentComment = comment; });
				uni.$on('afterPublishComment', data => {
					if (data.parentId) {
						let c = this.commentInfo.list.find(x => x.id === data.parentId);
						if (c) c.replyCount++;
					} else {
						this.commentInfo.list.unshift(data.newComment);
						this.moment.commentCount++;
					}
					this.parentComment = null;
				});
				// ... 其他监听逻辑保持不变，但建议统一使用 list 字段名
			}
		}
	}
</script>

<style>
	page {
		height: 100%;
		background-color: #fff;
	}

	.detail-container {
		display: flex;
		flex-direction: column;
		height: 100vh;
	}

	.detail-root {
		flex: 1;
		display: flex;
		flex-direction: column;
		overflow: hidden; /* 防止外层容器溢出 */
	}

	/* Tab 样式优化 */
	.tab-section {
		background-color: #fff;
		border-bottom: 1rpx solid #f5f5f5;
		margin-top: 10rpx;
	}

	.tab-nav-bar {
		display: flex;
		height: 90rpx;
		align-items: center;
		padding: 0 40rpx;
	}

	.tab-item {
		flex: 1;
		display: flex;
		justify-content: center;
		align-items: center;
		position: relative;
		height: 100%;
		color: #999;
		transition: all 0.2s;
	}

	.tab-item.active {
		color: #333;
		font-weight: bold;
	}

	.tab-label {
		font-size: 30rpx;
	}

	.tab-count {
		font-size: 22rpx;
		margin-left: 6rpx;
		color: #bbb;
	}

	.active .tab-count {
		color: #f6423d;
	}

	.tab-line {
		position: absolute;
		bottom: 0;
		width: 40rpx;
		height: 6rpx;
		background-color: #f6423d;
		border-radius: 3rpx;
	}

	/* 内容区 */
	.content-swiper {
		flex: 1;
	}

	.sub-scroll-view {
		height: 100%;
	}

	.load-status {
		padding: 40rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: #ccc;
	}
</style>