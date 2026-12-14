/**
 * VideoHub UI Enhancements (ui-ux-pro-max)
 * Progressive, dependency-free interactions paired with Bootstrap 5.3.
 */
(function () {
    'use strict';

    function initPasswordToggles() {
        document.addEventListener('click', function (event) {
            const toggleBtn = event.target.closest('[data-vh-password-toggle]');
            if (!toggleBtn) return;

            const targetSelector = toggleBtn.getAttribute('data-vh-password-toggle');
            const input = targetSelector
                ? document.querySelector(targetSelector)
                : toggleBtn.closest('.input-group')?.querySelector('input');

            if (!input) return;

            const isHidden = input.type === 'password';
            input.type = isHidden ? 'text' : 'password';
            toggleBtn.setAttribute('aria-pressed', String(isHidden));
            toggleBtn.setAttribute('aria-label', isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');

            const icon = toggleBtn.querySelector('i');
            if (icon) {
                icon.classList.toggle('fa-eye', !isHidden);
                icon.classList.toggle('fa-eye-slash', isHidden);
            }
        });
    }

    function initSubmitLoading() {
        document.addEventListener('submit', function (event) {
            const form = event.target;
            if (!(form instanceof HTMLFormElement)) return;
            if (form.hasAttribute('data-vh-no-loading') || form.hasAttribute('data-vh-confirm-form')) return;
            if ((form.method || 'get').toLowerCase() === 'get') return;
            if (typeof form.checkValidity === 'function' && !form.checkValidity()) return;

            const submitBtn = form.querySelector('button[type="submit"]:not([data-vh-no-loading])');
            if (!submitBtn || submitBtn.disabled) return;

            submitBtn.disabled = true;
            const loadingText = submitBtn.getAttribute('data-vh-loading-text') || 'Đang xử lý...';
            submitBtn.innerHTML =
                '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>' +
                loadingText;
        });
    }

    function initImagePreviews() {
        document.addEventListener('change', function (event) {
            const fileInput = event.target.closest('input[type="file"][data-vh-preview-target]');
            if (fileInput && fileInput.files && fileInput.files[0]) {
                const target = document.querySelector(fileInput.getAttribute('data-vh-preview-target'));
                if (!target) return;
                const reader = new FileReader();
                reader.onload = function (e) {
                    target.src = e.target.result;
                    target.classList.remove('d-none');
                    const wrap = target.closest('[data-vh-preview-wrap]');
                    if (wrap) wrap.classList.remove('d-none');
                };
                reader.readAsDataURL(fileInput.files[0]);
            }
        });

        document.addEventListener('change', function (event) {
            const urlInput = event.target.closest('input[data-vh-url-preview-target]');
            if (!urlInput) return;
            const val = (urlInput.value || '').trim();
            if (!/^https?:\/\/.+/i.test(val)) return;
            const target = document.querySelector(urlInput.getAttribute('data-vh-url-preview-target'));
            if (!target) return;
            target.src = val;
            target.classList.remove('d-none');
            const wrap = target.closest('[data-vh-preview-wrap]');
            if (wrap) wrap.classList.remove('d-none');
        });
    }

    function initConfirmModal() {
        const modalEl = document.getElementById('vhConfirmModal');
        if (!modalEl || typeof bootstrap === 'undefined') return;

        const titleEl = modalEl.querySelector('#vhConfirmTitle');
        const messageEl = modalEl.querySelector('#vhConfirmMessage');
        const confirmBtn = modalEl.querySelector('#vhConfirmActionBtn');
        const modal = bootstrap.Modal.getOrCreateInstance(modalEl);

        let pendingHref = null;
        let pendingForm = null;
        let openerEl = null;

        document.addEventListener('click', function (event) {
            const trigger = event.target.closest('[data-vh-confirm-href]');
            if (!trigger) return;
            event.preventDefault();

            openerEl = trigger;
            pendingHref = trigger.getAttribute('data-vh-confirm-href') || trigger.getAttribute('href');
            pendingForm = null;

            if (titleEl) {
                titleEl.textContent = trigger.getAttribute('data-vh-confirm-title') || 'Xác nhận thao tác';
            }
            if (messageEl) {
                messageEl.textContent = trigger.getAttribute('data-vh-confirm-message') || 'Bạn có chắc chắn muốn thực hiện thao tác này?';
            }
            modal.show();
        });

        document.addEventListener('submit', function (event) {
            const form = event.target;
            if (!(form instanceof HTMLFormElement)) return;
            if (!form.hasAttribute('data-vh-confirm-form')) return;
            if (form.dataset.vhConfirmed === 'true') return;

            event.preventDefault();
            openerEl = document.activeElement;
            pendingForm = form;
            pendingHref = null;

            if (titleEl) {
                titleEl.textContent = form.getAttribute('data-vh-confirm-title') || 'Xác nhận xóa';
            }
            if (messageEl) {
                messageEl.textContent = form.getAttribute('data-vh-confirm-message') || 'Bạn có chắc chắn muốn xóa mục này?';
            }
            modal.show();
        });

        if (confirmBtn) {
            confirmBtn.addEventListener('click', function () {
                if (pendingForm) {
                    pendingForm.dataset.vhConfirmed = 'true';
                    pendingForm.submit();
                    return;
                }
                if (pendingHref) {
                    window.location.href = pendingHref;
                }
            });
        }

        modalEl.addEventListener('hidden.bs.modal', function () {
            pendingHref = null;
            pendingForm = null;
            if (openerEl && typeof openerEl.focus === 'function') {
                openerEl.focus();
            }
            openerEl = null;
        });
    }

    function initAutoHideAlerts() {
        if (typeof bootstrap === 'undefined') return;
        const alerts = document.querySelectorAll('.alert-success[data-vh-autohide]');
        alerts.forEach(function (alertEl) {
            window.setTimeout(function () {
                if (document.body.contains(alertEl)) {
                    bootstrap.Alert.getOrCreateInstance(alertEl).close();
                }
            }, 5000);
        });
    }

    function initOtpInputs() {
        document.addEventListener('input', function (event) {
            const otpInput = event.target.closest('[data-vh-otp-input]');
            if (!otpInput) return;
            const digitsOnly = otpInput.value.replace(/\D/g, '').slice(0, 6);
            if (otpInput.value !== digitsOnly) {
                otpInput.value = digitsOnly;
            }
        });
    }

    document.addEventListener('DOMContentLoaded', function () {
        initPasswordToggles();
        initSubmitLoading();
        initImagePreviews();
        initConfirmModal();
        initAutoHideAlerts();
        initOtpInputs();
    });
})();
