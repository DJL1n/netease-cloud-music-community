<template>
	<view class="friend-list-root">
		<view class="tab-header">
			<view class="tab-nav-main">
				<view 
					v-for="(tab, index) in tabs" 
					:key="index"
					class="tab-nav-item" 
					:class="{ 'tab-nav-item-active': curTabIndex === index }" 
					@click="updateCurTabIndex(index)"
				>
					<text>{{ tab.name }}</text>
					<text class="tab-nav-item-num">{{ tab.count }}</text>
				</view>
			</view>
		</view>

		<swiper 
			class="tab-swiper-content" 
			:duration="300" 
			:current="curTabIndex" 
			@change="handleSwiperChange"
		>
			<swiper-item>
				<scroll-view scroll-y class="scroll-view-list" @scrolltolower="onReachBottom">
					<view class="user-card" v-for="(user, index) in followInfo.userList" :key="user.id">
						<image class="user-avatar" mode="aspectFill" :src="user.avatarUrl || '/static/default-avatar.png'"></image>
						<view class="user-detail">
							<view class="user-name-row">
								<text class="user-name">{{user.name}}</text>
								<image class="gender-icon" :src="user.gender === 1 ? '../../static/icon/gender-boy.png' : '../../static/icon/gender-girl.png'"></image>
							</view>
							<view class="user-bio">{{ user.signature || '暂无个人简介' }}</view>
						</view>
						<view 
							:class="user.hasFollowed ? 'btn-follow-active' : 'btn-follow-none'" 
							@click.stop="toggleFollow(user)"
						>
							{{user.hasFollowed ? '已关注' : '+关注'}}
						</view>
					</view>
					<view class="empty-holder" v-if="followInfo.userList.length === 0 && !loading">
						<text>还没有关注任何人哦</text>
					</view>
				</scroll-view>
			</swiper-item>

			<swiper-item>
				<scroll-view scroll-y class="scroll-view-list" @scrolltolower="onReachBottom">
					<view class="user-card" v-for="(user, index) in fansInfo.userList" :key="user.id">
						<image class="user-avatar" mode="aspectFill" :src="user.avatarUrl || '/static/default-avatar.png'"></image>
						<view class="user-detail">
							<view class="user-name-row">
								<text class="user-name">{{user.name}}</text>
								<image class="gender-icon" :src="user.gender === 1 ? '../../static/icon/gender-boy.png' : '../../static/icon/gender-girl.png'"></image>
							</view>
							<view class="user-bio">{{ user.signature || '暂无个人简介' }}</view>
						</view>
						<view 
							:class="user.hasFollowed ? 'btn-follow-active' : 'btn-follow-none'" 
							@click.stop="toggleFollow(user)"
						>
							{{user.hasFollowed ? '已关注' : '+关注'}}
						</view>
					</view>
					<view class="empty-holder" v-if="fansInfo.userList.length === 0 && !loading">
						<text>目前还没有粉丝哦</text>
					</view>
				</scroll-view>
			</swiper-item>
		</swiper>
	</view>
</template>