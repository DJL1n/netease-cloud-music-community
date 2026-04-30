export default {

	// 发送post请求，参数为json，响应为json
	async postJson(apiUrl, data, fromPage = "/pages/index/index") {
		let loginUser = uni.getStorageSync("loginUser");
		if (!loginUser || !loginUser.token) {
			console.log("[postJson] 本地无loginUser, apiUrl =", apiUrl);
			uni.redirectTo({
				url: `/pages/login/login?fromPage=${fromPage}`
			});
			return [null, "请重新登录"];
		}

		const requestUrl = getApp().globalData.domain + apiUrl;
		const startTime = Date.now();

		console.log("[request start]", {
			apiUrl,
			requestUrl,
			data,
			token: loginUser.token
		});

		let [error, res] = await uni.request({
			url: requestUrl,
			method: "POST",
			data: data,
			dataType: "json",
			timeout: 15000,
			header: {
				"token": loginUser.token
			}
		});

		const duration = Date.now() - startTime;

		console.log("[request end]", {
			apiUrl,
			requestUrl,
			duration: duration + "ms",
			error,
			res
		});

		if (error || !res) {
			console.log("[request fail detail]", {
				apiUrl,
				requestUrl,
				error
			});

			let errMsg = "请求异常";
			if (error && error.errMsg) {
				errMsg = error.errMsg;
			}

			uni.showToast({
				title: "请求异常",
				duration: 1000,
			});
			return [null, errMsg];
		}

		if (res.statusCode !== 200) {
			console.log("[request statusCode error]", {
				apiUrl,
				requestUrl,
				statusCode: res.statusCode,
				res
			});

			uni.showToast({
				title: "服务器内部错误",
				duration: 1000,
			});
			return [null, "服务器内部错误"];
		}

		if (!res.data) {
			console.log("[request empty data]", {
				apiUrl,
				requestUrl,
				res
			});

			uni.showToast({
				title: "响应数据为空",
				duration: 1000,
			});
			return [null, "响应数据为空"];
		}

		if (res.data.retcode !== 0) {
			console.log("[request business error]", {
				apiUrl,
				requestUrl,
				retcode: res.data.retcode,
				retdesc: res.data.retdesc,
				body: res.data.body
			});

			// token失效
			if (res.data.retcode === 100001 || res.data.retcode === 100002) {
				console.log("[token校验失败]", apiUrl);
				uni.redirectTo({
					url: `/pages/login/login?fromPage=${fromPage}`
				});
				uni.setStorageSync("loginUser", null);
				uni.showToast({
					title: "请重新登录",
					duration: 2000,
				});
				return [null, "请重新登录"];
			}

			uni.showToast({
				title: "接口异常" + res.data.retcode,
				duration: 1000,
			});
			return [null, "接口异常" + res.data.retcode];
		}

		return [res.data, null];
	},

	// 上传文件
	async uploadFile(tempFilePath) {
		let loginUser = uni.getStorageSync("loginUser");
		if (!loginUser || !loginUser.token) {
			uni.reLaunch({
				url: "/pages/login/login"
			});
			return [null, "请重新登录"];
		}

		const requestUrl = getApp().globalData.domain + "/oss/uploadImageOrVideo";
		const startTime = Date.now();

		console.log("[upload start]", {
			requestUrl,
			tempFilePath
		});

		let [error, res] = await uni.uploadFile({
			url: requestUrl,
			filePath: tempFilePath,
			name: "file",
			timeout: 20000,
			header: {
				"token": loginUser.token
			}
		});

		const duration = Date.now() - startTime;

		console.log("[upload end]", {
			requestUrl,
			duration: duration + "ms",
			error,
			res
		});

		if (error || !res) {
			uni.showToast({
				title: "上传图片失败",
				duration: 1000,
			});
			return [null, "上传图片失败"];
		}

		var data = JSON.parse(res.data);

		if (res.statusCode !== 200) {
			uni.showToast({
				title: "服务器内部错误",
				duration: 1000,
			});
			return [null, "服务器内部错误"];
		}

		if (data.retcode !== 0) {
			uni.showToast({
				title: "接口异常" + data.retcode,
				duration: 1000,
			});

			// token失效
			if (data.retcode === 100001 || data.retcode === 100002) {
				uni.reLaunch({
					url: "/pages/login/login"
				});
				uni.setStorageSync("loginUser", null);
				uni.showToast({
					title: "请重新登录",
					duration: 2000,
				});
			}
			return [null, "接口异常" + data.retcode];
		}

		return [data.body, null];
	}
}