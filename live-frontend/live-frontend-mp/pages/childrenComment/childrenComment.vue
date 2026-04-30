<template>
	<view class="comment-detail-root">
		<view class="main-comment-section">
			<comment 
				v-if="comment && comment.content" 
				:comment="comment" 
				:parentId="0" 
				:single="true"
			></comment>
		</view>

		<view class="comment-divider">
			<text class="divider-text">全部回复 ({{commentInfo.commentList.length}})</text>
		</view>

		<view class="reply-list-section">
			<commentList 
				:commentList="commentInfo.commentList" 
				:parentId="parentId" 
				title=" "
			></commentList>
			
			<view class="load-status" v-if="commentInfo.commentList.length > 0">
				<text>{{ loading ? '加载中...' : '已经到底啦' }}</text>
			</view>
			
			<view class="empty-reply" v-if="!loading && commentInfo.commentList.length === 0">
				<view class="empty-icon">💬</view>
				<text>暂无回复，快来抢沙发吧</text>
			</view>
		</view>

		<publishComment 
			:newComment="newComment" 
			:parentComment="parentComment" 
			:momentId="momentId" 
			pageType="childrenComment"
			:parentId="parentId"
		></publishComment>
		
		<view class="safe-bottom-holder"></view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';
	import comment from '../../components/comment/comment.vue';
	import commentList from '../../components/commentList/commentList.vue';
	import publishComment from '../../components/publishComment/publishComment.vue';

	export default {
		components: {
			comment,
			commentList,
			publishComment
		},
		data() {
			return {
				parentId: 0,
				momentId: 0,
				loading: false,
				comment: {},
				commentInfo: {
					commentList: [],
					pageNo: 1,
					pageSize: 20
				},
				parentComment: null,
				newComment: {
					momentId: null,
					content: "",
					parentId: 0,
					replyToId: 0
				},
			}
		},

		async onLoad(options) {
			this.parentId = Number(options.parentId);
			this.momentId = Number(options.momentId);
			
			// 初始化加载
			await this.initData();

			// 注册全局事件监听
			this.initEventListeners();
		},

		// 页面卸载时务必移除监听，防止内存溢出和逻辑重复触发
		onUnload() {
			uni.$off('goToReplyComment');
			uni.$off('afterPublishComment');
			uni.$off('updateCommentLikeCount');
			uni.$off('updateCommentHasLiked');
			uni.$off('updateCommentHasFollowed');
		},

		async onReachBottom() {
			await this.loadCommentInfo();
		},

		methods: {
			async initData() {
				uni.showLoading({ title: '加载中...' });
				
				// 加载主评论详情
				let [detailData] = await httpUtils.postJson("/comment/getCommentDetail", {
					commentId: this.parentId
				});
				if(detailData && detailData.body) {
					this.comment = detailData.body;
				}

				// 加载回复列表
				await this.loadCommentInfo();
				uni.hideLoading();
			},

			initEventListeners() {
				// 监听去回复某人
				uni.$on('goToReplyComment', comment => {
					this.parentComment = comment;
				});

				// 监听评论发布成功
				uni.$on('afterPublishComment', data => {
					this.commentInfo.commentList.unshift(data.newComment);
					this.newComment.content = "";
					this.parentComment = null;
					uni.showToast({ title: '回复成功', icon: 'none' });
				});

				// 监听点赞数更新
				uni.$on('updateCommentLikeCount', event => {
					const item = this.commentInfo.commentList.find(c => c.id === event.id);
					if (item) item.likeCount = event.likeCount;
					if (this.comment.id === event.id) this.comment.likeCount = event.likeCount;
				});

				// 监听点赞状态更新
				uni.$on('updateCommentHasLiked', event => {
					const item = this.commentInfo.commentList.find(c => c.id === event.id);
					if (item) item.hasLiked = event.hasLiked;
					if (this.comment.id === event.id) this.comment.hasLiked = event.hasLiked;
				});

				// 监听关注状态更新
				uni.$on('updateCommentHasFollowed', event => {
					if (this.comment.userId === event.userId) {
						this.comment.hasFollowed = event.hasFollowed;
					}
					this.commentInfo.commentList.forEach(item => {
						if (item.userId === event.userId) {
							item.hasFollowed = event.hasFollowed;
						}
					});
				});
			},

			async loadCommentInfo() {
				if (this.loading) return;
				this.loading = true;

				try {
					let [res] = await httpUtils.postJson("/comment/queryMomentComment", {
						momentId: this.momentId,
						parentId: this.parentId,
						pageNo: this.commentInfo.pageNo,
						pageSize: this.commentInfo.pageSize
					});
					
					if (res && res.body && res.body.length > 0) {
						this.commentInfo.commentList = this.commentInfo.commentList.concat(res.body);
						this.commentInfo.pageNo++;
					}
				} finally {
					this.loading = false;
				}
			}
		}
	}
</script>

<style>
	page {
		background-color: #ffffff;
	}

	.comment-detail-root {
		padding-bottom: 120rpx; /* 为底部发布栏留出空间 */
	}

	/* 主评论背景稍微加深一点区分 */
	.main-comment-section {
		background-color: #ffffff;
		padding-bottom: 20rpx;
	}

	/* 优雅的分割线样式 */
	.comment-divider {
		height: 80rpx;
		background-color: #f8f9fb;
		display: flex;
		align-items: center;
		padding: 0 30rpx;
		border-top: 1rpx solid #eee;
		border-bottom: 1rpx solid #eee;
	}

	.divider-text {
		font-size: 26rpx;
		color: #666;
		font-weight: bold;
	}

	.reply-list-section {
		padding: 0 10rpx;
	}

	/* 加载状态文字 */
	.load-status {
		text-align: center;
		padding: 40rpx 0;
		font-size: 24rpx;
		color: #bbb;
	}

	/* 空回复状态 */
	.empty-reply {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 100rpx;
		color: #ccc;
	}

	.empty-icon {
		font-size: 80rpx;
		margin-bottom: 20rpx;
		opacity: 0.5;
	}

	/* 底部安全区占位 */
	.safe-bottom-holder {
		height: env(safe-area-inset-bottom);
		width: 100%;
	}
</style>