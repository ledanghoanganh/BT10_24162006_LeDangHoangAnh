function fillJwtDemoAccount(login, password) {
	var emailInput = document.getElementById('email');
	var passInput = document.getElementById('password');
	if (emailInput) { emailInput.value = login; }
	if (passInput) { passInput.value = password; }
	var loginBtn = document.getElementById('Login');
	if (loginBtn) { loginBtn.focus(); }
}

$(document).ready(function() {

	function escapeHtml(str) {
		return String(str === null || str === undefined ? '' : str)
			.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
			.replace(/"/g, '&quot;').replace(/'/g, '&#39;');
	}

	function getInitials(name, email) {
		var source = (name && name.trim()) ? name.trim() : (email || '?');
		var parts = source.split(/\s+/).filter(Boolean);
		if (parts.length >= 2) {
			return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
		}
		return source.charAt(0).toUpperCase();
	}

	function b64urlToString(part) {
		var b64 = part.replace(/-/g, '+').replace(/_/g, '/');
		while (b64.length % 4) { b64 += '='; }
		var bin = atob(b64);
		var bytes = new Uint8Array(bin.length);
		for (var i = 0; i < bin.length; i++) { bytes[i] = bin.charCodeAt(i); }
		return new TextDecoder('utf-8').decode(bytes);
	}

	function decodeJwt(token) {
		try {
			var parts = token.split('.');
			if (parts.length !== 3) { return null; }
			return {
				header: JSON.parse(b64urlToString(parts[0])),
				payload: JSON.parse(b64urlToString(parts[1])),
				parts: parts
			};
		} catch (e) {
			return null;
		}
	}

	function formatDateTime(val) {
		if (val === null || val === undefined || val === '') { return '-'; }
		var d = (typeof val === 'number') ? new Date(val * 1000) : new Date(val);
		if (isNaN(d.getTime())) { return '-'; }
		return d.toLocaleString('vi-VN');
	}

	function showAlert($el, type, message) {
		var isSuccess = (type === 'success');
		$el.removeClass('d-none alert-danger alert-success alert-info')
			.addClass(isSuccess ? 'alert-success' : 'alert-danger')
			.html('<i class="fa ' + (isSuccess ? 'fa-check-circle' : 'fa-exclamation-circle') + ' me-1" aria-hidden="true"></i>' + escapeHtml(message));
		if (!isSuccess) { $el.trigger('focus'); }
	}

	function hideAlert($el) {
		$el.addClass('d-none').empty();
	}

	function setButtonLoading($btn, isLoading, loadingText) {
		if (isLoading) {
			$btn.data('default-html', $btn.html());
			$btn.prop('disabled', true).attr('aria-busy', 'true')
				.html('<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>' + escapeHtml(loadingText));
		} else {
			$btn.prop('disabled', false).removeAttr('aria-busy').html($btn.data('default-html') || $btn.text());
		}
	}

	function errorMessage(xhr, fallback) {
		var r = xhr && xhr.responseJSON;
		if (r) {
			if (r.description && r.description.indexOf('Unknown internal') !== 0) { return r.description; }
			if (r.detail) { return r.detail; }
		}
		if (xhr && xhr.status === 0) { return 'Không thể kết nối tới máy chủ.'; }
		return fallback;
	}

	function setFieldError($input, $err, message) {
		if (message) {
			$input.addClass('is-invalid').attr('aria-invalid', 'true');
			$err.text(message).removeClass('d-none');
		} else {
			$input.removeClass('is-invalid').removeAttr('aria-invalid');
			$err.addClass('d-none').text('');
		}
		return !message;
	}

	function copyText(text, $labelEl, defaultText) {
		if (!text) { return; }
		var done = function() {
			$labelEl.text('Đã sao chép');
			setTimeout(function() { $labelEl.text(defaultText); }, 1800);
		};
		if (navigator.clipboard && window.isSecureContext !== false) {
			navigator.clipboard.writeText(text).then(done, fallbackCopy);
		} else {
			fallbackCopy();
		}
		function fallbackCopy() {
			var ta = document.createElement('textarea');
			ta.value = text;
			document.body.appendChild(ta);
			ta.select();
			try { document.execCommand('copy'); done(); } catch (err) { /* ignore */ }
			document.body.removeChild(ta);
		}
	}

	var EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

	/* ---------------- Auth Page (/jwt-login) ---------------- */
	if ($('#loginForm').length > 0) {

		function switchTab(target) {
			var isLogin = (target === 'login');
			$('#tab-login').attr('aria-selected', isLogin).attr('tabindex', isLogin ? 0 : -1);
			$('#tab-signup').attr('aria-selected', !isLogin).attr('tabindex', isLogin ? -1 : 0);
			$('#panel-login').prop('hidden', !isLogin);
			$('#panel-signup').prop('hidden', isLogin);
		}
		$('#tab-login').on('click', function() { switchTab('login'); });
		$('#tab-signup').on('click', function() { switchTab('signup'); });
		$('.vh-jwt-tabs').on('keydown', '[role=tab]', function(e) {
			if (e.key === 'ArrowRight' || e.key === 'ArrowLeft') {
				var goSignup = $(this).attr('id') === 'tab-login';
				switchTab(goSignup ? 'signup' : 'login');
				$(goSignup ? '#tab-signup' : '#tab-login').trigger('focus');
			}
		});

		var params = new URLSearchParams(window.location.search);
		if (params.get('expired')) {
			showAlert($('#loginAlert'), 'error', 'Phiên JWT đã hết hạn, bị thu hồi hoặc không hợp lệ. Vui lòng đăng nhập lại.');
		} else if (params.get('revoked')) {
			showAlert($('#loginAlert'), 'success', 'Token đã được thu hồi trong database và đăng xuất an toàn.');
		}

		function validateRequired($i, $e, msg) {
			return setFieldError($i, $e, $.trim($i.val()) ? '' : msg);
		}
		function validateEmail($i, $e) {
			var v = $.trim($i.val());
			if (!v) { return setFieldError($i, $e, 'Vui lòng nhập email.'); }
			if (!EMAIL_RE.test(v)) { return setFieldError($i, $e, 'Email không hợp lệ.'); }
			return setFieldError($i, $e, '');
		}
		function validatePassword($i, $e, min) {
			var v = $i.val();
			if (!v) { return setFieldError($i, $e, 'Vui lòng nhập mật khẩu.'); }
			if (v.length < min) { return setFieldError($i, $e, 'Mật khẩu tối thiểu ' + min + ' ký tự.'); }
			return setFieldError($i, $e, '');
		}

		$('#email').on('blur', function() { if ($(this).val()) { validateRequired($('#email'), $('#emailError'), 'Vui lòng nhập email hoặc username.'); } });
		$('#password').on('blur', function() { if ($(this).val()) { validatePassword($('#password'), $('#passwordError'), 1); } });
		$('#regFullName').on('blur', function() { if ($(this).val()) { validateRequired($('#regFullName'), $('#regFullNameError'), 'Vui lòng nhập họ tên.'); } });
		$('#regEmail').on('blur', function() { if ($(this).val()) { validateEmail($('#regEmail'), $('#regEmailError')); } });
		$('#regPassword').on('blur', function() { if ($(this).val()) { validatePassword($('#regPassword'), $('#regPasswordError'), 6); } });

		$('#loginForm').on('submit', function(e) {
			e.preventDefault();
			var $alert = $('#loginAlert');
			hideAlert($alert);

			var okUser = validateRequired($('#email'), $('#emailError'), 'Vui lòng nhập email hoặc username.');
			var okPass = validatePassword($('#password'), $('#passwordError'), 1);
			if (!okUser) { $('#email').trigger('focus'); return; }
			if (!okPass) { $('#password').trigger('focus'); return; }

			var identifier = $.trim($('#email').val());
			var $btn = $('#Login');
			setButtonLoading($btn, true, 'Đang xác thực...');
			$.ajax({
				type: 'POST',
				url: '/auth/login',
				dataType: 'json',
				contentType: 'application/json; charset=utf-8',
				data: JSON.stringify({ email: identifier, username: identifier, password: $('#password').val() }),
				success: function(data) {
					localStorage.token = data.token;
					if (data.refreshToken) {
						localStorage.refreshToken = data.refreshToken;
					}
					window.location.href = '/user/profile';
				},
				error: function(xhr) {
					setButtonLoading($btn, false);
					showAlert($alert, 'error', errorMessage(xhr, 'Đăng nhập thất bại. Vui lòng kiểm tra lại tài khoản và mật khẩu.'));
				}
			});
		});

		$('#signupForm').on('submit', function(e) {
			e.preventDefault();
			var $alert = $('#signupAlert');
			hideAlert($alert);

			var okName = validateRequired($('#regFullName'), $('#regFullNameError'), 'Vui lòng nhập họ tên.');
			var okEmail = validateEmail($('#regEmail'), $('#regEmailError'));
			var okPass = validatePassword($('#regPassword'), $('#regPasswordError'), 6);
			if (!okName) { $('#regFullName').trigger('focus'); return; }
			if (!okEmail) { $('#regEmail').trigger('focus'); return; }
			if (!okPass) { $('#regPassword').trigger('focus'); return; }

			var email = $.trim($('#regEmail').val());
			var images = $.trim($('#regImages').val());
			var $btn = $('#Signup');
			setButtonLoading($btn, true, 'Đang tạo tài khoản...');
			$.ajax({
				type: 'POST',
				url: '/auth/signup',
				dataType: 'json',
				contentType: 'application/json; charset=utf-8',
				data: JSON.stringify({
					fullName: $.trim($('#regFullName').val()),
					email: email,
					password: $('#regPassword').val(),
					images: images ? images : null
				}),
				success: function() {
					setButtonLoading($btn, false);
					$('#signupForm')[0].reset();
					switchTab('login');
					$('#email').val(email);
					showAlert($('#loginAlert'), 'success', 'Đăng ký thành công. Hãy nhập mật khẩu để đăng nhập JWT.');
					$('#password').trigger('focus');
				},
				error: function(xhr) {
					setButtonLoading($btn, false);
					showAlert($alert, 'error', errorMessage(xhr, 'Đăng ký thất bại. Vui lòng thử lại.'));
				}
			});
		});
	}

	/* ---------------- Profile Page (/user/profile) ---------------- */
	if ($('#profile').length > 0) {
		if (!localStorage.token) {
			window.location.href = '/jwt-login';
			return;
		}

		var countdownTimer = null;

		function authHeader(xhr) {
			xhr.setRequestHeader('Authorization', 'Bearer ' + localStorage.token);
		}

		function clearTokenStorage() {
			localStorage.removeItem('token');
			localStorage.removeItem('refreshToken');
		}

		function redirectExpired() {
			clearTokenStorage();
			window.location.href = '/jwt-login?expired=1';
		}

		function renderTokenInspector(accessToken, refreshToken) {
			if (countdownTimer) {
				clearInterval(countdownTimer);
				countdownTimer = null;
			}
			var decoded = decodeJwt(accessToken);
			if (decoded) {
				$('#jwtTokenDisplay').html(
					'<span class="vh-jwt-part-header">' + escapeHtml(decoded.parts[0]) + '</span><span class="vh-jwt-dot">.</span>' +
					'<span class="vh-jwt-part-payload">' + escapeHtml(decoded.parts[1]) + '</span><span class="vh-jwt-dot">.</span>' +
					'<span class="vh-jwt-part-signature">' + escapeHtml(decoded.parts[2]) + '</span>');
				$('#jwtAlg').text(decoded.header.alg || '-');
				$('#jwtTyp').text(decoded.header.typ || '-');
				$('#jwtSub').text(decoded.payload.sub || '-');
				$('#jwtRole').text(decoded.payload.role || '-');
				$('#jwtJti').text(decoded.payload.jti || '-');
				$('#jwtIat').text(formatDateTime(decoded.payload.iat));
				$('#jwtExp').text(formatDateTime(decoded.payload.exp));

				var exp = decoded.payload.exp;
				var tick = function() {
					var $c = $('#jwtCountdown');
					if (!exp) { $c.text('-'); return; }
					var left = Math.floor(exp - Date.now() / 1000);
					$c.removeClass('vh-countdown-ok vh-countdown-warn vh-countdown-expired');
					if (left <= 0) {
						$c.text('Token đã hết hạn').addClass('vh-countdown-expired');
						return;
					}
					var h = Math.floor(left / 3600), m = Math.floor((left % 3600) / 60), s = left % 60;
					$c.text(String(h).padStart(2, '0') + ':' + String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0'))
						.addClass(left < 300 ? 'vh-countdown-warn' : 'vh-countdown-ok');
				};
				tick();
				countdownTimer = setInterval(tick, 1000);
			} else {
				$('#jwtTokenDisplay').text(accessToken || '-');
			}
			$('#refreshTokenDisplay').text(refreshToken || 'Chưa có refresh token (hãy đăng nhập lại)');
		}

		renderTokenInspector(localStorage.token, localStorage.refreshToken);

		$('#copyTokenBtn').on('click', function() {
			copyText(localStorage.token, $('#copyTokenLabel'), 'Sao chép Access');
		});

		$('#copyRefreshBtn').on('click', function() {
			copyText(localStorage.refreshToken, $('#copyRefreshLabel'), 'Sao chép Refresh');
		});

		// Refresh token (Rotation)
		$('#refreshTokenBtn').on('click', function() {
			hideAlert($('#dashboardAlert'));
			hideAlert($('#dashboardSuccess'));
			if (!localStorage.refreshToken) {
				showAlert($('#dashboardAlert'), 'error', 'Không tìm thấy Refresh Token. Vui lòng đăng nhập lại.');
				return;
			}
			var $btn = $(this);
			setButtonLoading($btn, true, 'Đang làm mới...');
			$.ajax({
				type: 'POST',
				url: '/auth/refresh',
				dataType: 'json',
				contentType: 'application/json; charset=utf-8',
				data: JSON.stringify({ refreshToken: localStorage.refreshToken }),
				success: function(data) {
					setButtonLoading($btn, false);
					localStorage.token = data.token;
					if (data.refreshToken) {
						localStorage.refreshToken = data.refreshToken;
					}
					renderTokenInspector(localStorage.token, localStorage.refreshToken);
					loadUserTokens();
					showAlert($('#dashboardSuccess'), 'success', 'Đã xoay vòng (rotate) Access Token & Refresh Token mới thành công!');
				},
				error: function(xhr) {
					setButtonLoading($btn, false);
					showAlert($('#dashboardAlert'), 'error', errorMessage(xhr, 'Không thể làm mới token.'));
					if (xhr.status === 401 || xhr.status === 403) {
						setTimeout(redirectExpired, 1200);
					}
				}
			});
		});

		// Profile
		$.ajax({
			type: 'GET',
			url: '/users/me',
			dataType: 'json',
			beforeSend: authHeader,
			success: function(data) {
				$('#profile').text(data.fullName || data.username || '');
				$('#profileEmail').text(data.email || '');
				$('#profileId').text(data.id !== undefined ? data.id : '-');
				$('#profileUsername').text(data.username || '-');
				$('#profileStatus').text(data.enabled ? 'Enabled' : 'Disabled');
				$('#profileCreatedAt').text(formatDateTime(data.createdAt));
				$('#profileRoleBadge').text(data.role || 'ROLE_USER');
				$('#avatarFallback').text(getInitials(data.fullName, data.email));

				var $img = $('#images');
				if (data.images) {
					$img.off('error').on('error', function() {
						$img.prop('hidden', true);
						$('#avatarFallback').prop('hidden', false);
					});
					$img.attr('src', data.images).prop('hidden', false);
					$('#avatarFallback').prop('hidden', true);
				} else {
					$img.prop('hidden', true);
					$('#avatarFallback').prop('hidden', false);
				}
				$('#profileSkeleton').prop('hidden', true);
				$('#profileContent').prop('hidden', false);
			},
			error: function(xhr) {
				if (xhr.status === 401 || xhr.status === 403) {
					redirectExpired();
				} else {
					$('#profileSkeleton').prop('hidden', true);
					showAlert($('#dashboardAlert'), 'error', errorMessage(xhr, 'Không thể tải thông tin người dùng.'));
				}
			}
		});

		// DB Token Management Table
		function loadUserTokens() {
			var $body = $('#tokensTableBody');
			$body.html('<tr><td colspan="7" class="text-center text-muted py-4">Đang tải danh sách token...</td></tr>');
			$.ajax({
				type: 'GET',
				url: '/users/tokens',
				dataType: 'json',
				beforeSend: authHeader,
				success: function(tokens) {
					var activeCount = tokens.filter(function(t) { return t.active; }).length;
					$('#tokensSummaryBadge').text(activeCount + ' / ' + tokens.length + ' đang hoạt động');
					if (!tokens.length) {
						$body.html('<tr><td colspan="7" class="text-center text-muted py-4">Chưa có token nào trong database.</td></tr>');
						return;
					}
					var rows = tokens.map(function(t) {
						var typeBadge = t.tokenType === 'ACCESS'
							? '<span class="vh-badge vh-badge-indigo">ACCESS</span>'
							: '<span class="vh-badge vh-badge-warning">REFRESH</span>';
						if (t.currentSession) {
							typeBadge += ' <span class="vh-badge vh-badge-success">Hiện tại</span>';
						}
						var statusHtml;
						if (t.revoked) {
							statusHtml = '<span class="vh-badge vh-badge-danger">Đã thu hồi</span>' +
								(t.revokeReason ? '<div class="small text-muted mt-1">' + escapeHtml(t.revokeReason) + '</div>' : '');
						} else if (t.expired) {
							statusHtml = '<span class="vh-badge vh-badge-warning">Hết hạn</span>';
						} else {
							statusHtml = '<span class="vh-badge vh-badge-success">Hoạt động</span>';
						}
						var actionHtml = !t.revoked
							? '<button type="button" class="btn vh-btn-ghost btn-sm rounded-pill px-3 text-danger fw-semibold js-revoke-token" data-id="' + escapeHtml(t.id) + '" data-current="' + (t.currentSession ? '1' : '0') + '"><i class="fa fa-ban me-1" aria-hidden="true"></i>Thu hồi</button>'
							: '<span class="small text-muted">-</span>';

						return '<tr>' +
							'<td class="vh-tabular">' + escapeHtml(t.id) + '</td>' +
							'<td>' + typeBadge + '</td>' +
							'<td class="vh-mono small">' + escapeHtml(t.jti) + '</td>' +
							'<td class="small text-muted">' + escapeHtml(formatDateTime(t.issuedAt)) + '</td>' +
							'<td class="small text-muted">' + escapeHtml(formatDateTime(t.expiresAt)) + '</td>' +
							'<td>' + statusHtml + '</td>' +
							'<td class="text-end">' + actionHtml + '</td>' +
							'</tr>';
					});
					$body.html(rows.join(''));
				},
				error: function(xhr) {
					$body.html('<tr><td colspan="7" class="text-center text-danger py-4">Không thể tải danh sách token.</td></tr>');
					if (xhr.status === 401 || xhr.status === 403) { redirectExpired(); }
				}
			});
		}

		$('#tokensTableBody').on('click', '.js-revoke-token', function() {
			var $btn = $(this);
			var id = $btn.data('id');
			var isCurrent = String($btn.data('current')) === '1';
			setButtonLoading($btn, true, 'Đang thu hồi...');
			$.ajax({
				type: 'POST',
				url: '/users/tokens/' + encodeURIComponent(id) + '/revoke',
				dataType: 'json',
				beforeSend: authHeader,
				success: function(res) {
					if (isCurrent) {
						clearTokenStorage();
						window.location.href = '/jwt-login?revoked=1';
						return;
					}
					showAlert($('#dashboardSuccess'), 'success', (res && res.message) || ('Đã thu hồi token #' + id));
					loadUserTokens();
				},
				error: function(xhr) {
					setButtonLoading($btn, false);
					showAlert($('#dashboardAlert'), 'error', errorMessage(xhr, 'Không thể thu hồi token.'));
				}
			});
		});

		$('#revokeAllBtn').on('click', function() {
			var $btn = $(this);
			setButtonLoading($btn, true, 'Đang thu hồi...');
			$.ajax({
				type: 'POST',
				url: '/users/tokens/revoke-all',
				dataType: 'json',
				beforeSend: authHeader,
				success: function() {
					clearTokenStorage();
					window.location.href = '/jwt-login?revoked=1';
				},
				error: function(xhr) {
					setButtonLoading($btn, false);
					showAlert($('#dashboardAlert'), 'error', errorMessage(xhr, 'Không thể thu hồi toàn bộ token.'));
				}
			});
		});

		loadUserTokens();
		$('#refreshTokensBtn').on('click', loadUserTokens);

		// Users directory
		function loadAllUsers() {
			var $body = $('#usersTableBody');
			$body.html('<tr><td colspan="7" class="text-center text-muted py-4">Đang tải dữ liệu...</td></tr>');
			$.ajax({
				type: 'GET',
				url: '/users/',
				dataType: 'json',
				beforeSend: authHeader,
				success: function(users) {
					$('#usersCount').text(users.length);
					if (!users.length) {
						$body.html('<tr><td colspan="7" class="text-center text-muted py-4">Chưa có người dùng nào.</td></tr>');
						return;
					}
					var rows = users.map(function(u) {
						var avatar = u.images
							? '<img class="rounded-circle border flex-shrink-0" src="' + escapeHtml(u.images) + '" alt="" width="32" height="32" style="object-fit:cover;" onerror="this.style.display=\'none\'">'
							: '<span class="rounded-circle d-inline-flex align-items-center justify-content-center fw-bold flex-shrink-0" style="width:32px;height:32px;font-size:12px;background:#DBEAFE;color:#2563EB;" aria-hidden="true">' + escapeHtml(getInitials(u.fullName, u.email)) + '</span>';
						var statusBadge = u.enabled
							? '<span class="vh-badge vh-badge-success">Enabled</span>'
							: '<span class="vh-badge vh-badge-danger">Locked</span>';
						return '<tr>' +
							'<td class="vh-tabular">' + escapeHtml(u.id) + '</td>' +
							'<td><span class="d-flex align-items-center gap-2 fw-semibold">' + avatar + '<span>' + escapeHtml(u.fullName) + '</span></span></td>' +
							'<td class="vh-mono small">' + escapeHtml(u.username) + '</td>' +
							'<td>' + escapeHtml(u.email) + '</td>' +
							'<td><span class="vh-badge vh-badge-indigo">' + escapeHtml(u.role) + '</span></td>' +
							'<td class="small text-muted">' + escapeHtml(formatDateTime(u.createdAt)) + '</td>' +
							'<td>' + statusBadge + '</td>' +
							'</tr>';
					});
					$body.html(rows.join(''));
				},
				error: function(xhr) {
					$body.html('<tr><td colspan="7" class="text-center text-danger py-4">Không thể tải danh sách người dùng.</td></tr>');
					if (xhr.status === 401 || xhr.status === 403) { redirectExpired(); }
				}
			});
		}
		loadAllUsers();
		$('#refreshUsersBtn').on('click', loadAllUsers);
	}

	// Logout + Revoke in DB
	$('#logout').on('click', function() {
		var accessToken = localStorage.token;
		var refreshToken = localStorage.refreshToken;
		var finish = function() {
			localStorage.removeItem('token');
			localStorage.removeItem('refreshToken');
			window.location.href = '/jwt-login?revoked=1';
		};
		if (!accessToken && !refreshToken) {
			finish();
			return;
		}
		$.ajax({
			type: 'POST',
			url: '/auth/revoke',
			contentType: 'application/json; charset=utf-8',
			data: JSON.stringify({ token: accessToken, refreshToken: refreshToken }),
			beforeSend: function(xhr) {
				if (accessToken) {
					xhr.setRequestHeader('Authorization', 'Bearer ' + accessToken);
				}
			},
			complete: finish
		});
	});
});
