(function () {
  const pathMap = {
    'home': '01_dashboard.html',
    'home-dashboard': '01_dashboard.html',
    'biddut-pao-electricity-marketplace-app': '01_dashboard.html',
    'marketplace': '02_marketplace.html',
    'marketplace-and-purchase': '02_marketplace.html',
    'electricity-marketplace': '02_marketplace.html',
    'sell': '03_sell_electricity.html',
    'sell-and-create-offer': '03_sell_electricity.html',
    'sell-electricity': '03_sell_electricity.html',
    'trades': '04_live_trades.html',
    'live-trades': '04_live_trades.html',
    'live-trades-and-timeline': '04_live_trades.html',
    'wallet': '05_wallet_escrow.html',
    'wallet-and-escrow': '05_wallet_escrow.html',
    'digital-wallet': '05_wallet_escrow.html',
    'receipt': '07_receipt_modal.html',
    'receipts': '07_receipt_modal.html',
    'settlement-receipt': '07_receipt_modal.html',
    'converter': '09_converter_diagnostics.html',
    'converter-diagnostics': '09_converter_diagnostics.html',
    'device': '09_converter_diagnostics.html',
    'device-health': '09_converter_diagnostics.html',
    'profile-settings': '08_user_profile.html',
    'user-profile-and-connected-converter-settings': '08_user_profile.html',
    'profile': '08_user_profile.html',
    'settings': '08_user_profile.html',
    'overview': '01_dashboard.html',
    'buy': '02_marketplace.html',
    'orders': '04_live_trades.html',
    'topup': '06_wallet_topup_modal.html'
  };

  document.addEventListener('click', function (e) {
    // 1. Check data-path
    const pathEl = e.target.closest('[data-path]');
    if (pathEl) {
      const dp = pathEl.getAttribute('data-path');
      if (pathMap[dp]) {
        e.preventDefault();
        const targetUrl = '/screens/' + pathMap[dp];
        if (window.parent && window.parent !== window && typeof window.parent.switchScreen === 'function') {
          window.parent.switchScreen(targetUrl, null);
        } else {
          window.location.href = targetUrl;
        }
        return;
      }
    }

    // 2. Check logo / brand click in sidebar top
    const logoEl = e.target.closest('.h-20.flex.items-center, img[alt*="Biddut Pao"]');
    if (logoEl && !e.target.closest('nav')) {
      const aside = logoEl.closest('aside');
      if (aside) {
        e.preventDefault();
        const targetUrl = '/screens/01_dashboard.html';
        if (window.parent && window.parent !== window && typeof window.parent.switchScreen === 'function') {
          window.parent.switchScreen(targetUrl, null);
        } else {
          window.location.href = targetUrl;
        }
        return;
      }
    }

    // 3. Check profile avatar / name click in header
    const profileEl = e.target.closest('header img, header [class*="rounded-full"]');
    if (profileEl && !profileEl.closest('button[aria-label="Notifications"]')) {
      if (window.location.pathname.indexOf('08_user_profile.html') === -1) {
        e.preventDefault();
        const targetUrl = '/screens/08_user_profile.html';
        if (window.parent && window.parent !== window && typeof window.parent.switchScreen === 'function') {
          window.parent.switchScreen(targetUrl, null);
        } else {
          window.location.href = targetUrl;
        }
        return;
      }
    }

    // 4. Check modal close/cancel buttons in 06 and 07
    // (buttons inside a modal are handled by that modal's own script)
    const currentFile = window.location.pathname.split('/').pop();
    if (currentFile === '06_wallet_topup_modal.html' || currentFile === '07_receipt_modal.html') {
      const closeBtn = e.target.closest('button, [role="button"]');
      if (closeBtn && !closeBtn.closest('[id$="Modal"]')) {
        const text = closeBtn.innerText.toLowerCase();
        if (text.includes('cancel') || text.includes('close') || closeBtn.id.toLowerCase().includes('close') || closeBtn.id.toLowerCase().includes('cancel')) {
          e.preventDefault();
          const targetUrl = '/screens/05_wallet_escrow.html';
          if (window.parent && window.parent !== window && typeof window.parent.switchScreen === 'function') {
            window.parent.switchScreen(targetUrl, null);
          } else {
            window.location.href = targetUrl;
          }
          return;
        }
      }
    }

    // 5. Check receipt button in 05_wallet_escrow
    if (currentFile === '05_wallet_escrow.html') {
      const receiptBtn = e.target.closest('button');
      if (receiptBtn && receiptBtn.innerText.toLowerCase().includes('receipt')) {
        e.preventDefault();
        const targetUrl = '/screens/07_receipt_modal.html';
        if (window.parent && window.parent !== window && typeof window.parent.switchScreen === 'function') {
          window.parent.switchScreen(targetUrl, null);
        } else {
          window.location.href = targetUrl;
        }
        return;
      }
    }

    // 6. Check trade row actions in 04_live_trades
    if (currentFile === '04_live_trades.html') {
      const actionBtn = e.target.closest('button[title="Inspect Telemetry"], button[title="Download Token Slip"]');
      if (actionBtn) {
        e.preventDefault();
        const targetUrl = actionBtn.getAttribute('title') === 'Inspect Telemetry'
          ? '/screens/09_converter_diagnostics.html'
          : '/screens/07_receipt_modal.html?tradeId=' + encodeURIComponent(actionBtn.getAttribute('data-trade-id') || '');
        if (window.parent && window.parent !== window && typeof window.parent.switchScreen === 'function') {
          window.parent.switchScreen(targetUrl, null);
        } else {
          window.location.href = targetUrl;
        }
        return;
      }
    }
  });

  // Highlight active nav item based on current file
  const curFile = window.location.pathname.split('/').pop() || '01_dashboard.html';
  document.querySelectorAll('aside nav a[data-path]').forEach(link => {
    const dp = link.getAttribute('data-path');
    if (pathMap[dp] === curFile) {
      link.classList.add('bg-primary-container', 'text-on-primary');
      link.classList.remove('text-on-surface-variant');
    }
  });

  const helpTerms = [
    ['Unit (kWh)', 'The amount of electricity. One unit is about 10 hours of a ceiling fan.'],
    ['Buying electricity', 'Pick an offer and pay. We keep your money safe until the electricity arrives.'],
    ['Selling electricity', 'Set your price. We send your extra solar to neighbors and pay you.'],
    ['Wallet', 'Your money inside Biddut Pao. Add money or withdraw whenever you like.'],
    ['Protected payment', 'Your money is held safely and only released when delivery is confirmed.'],
    ['Order', 'A purchase or a sale that you made. You can follow it in My orders.'],
    ['Technical details', 'Extra information about your solar device. You do not need it for everyday use.']
  ];

  function buildHelpModal() {
    if (document.getElementById('portal-help-modal')) {
      return;
    }
    const rows = helpTerms.map(function (item) {
      return '<div class="py-3 border-b border-surface-container last:border-0">' +
        '<p class="font-body-md text-body-md font-semibold text-on-surface">' + item[0] + '</p>' +
        '<p class="font-body-sm text-body-sm text-on-surface-variant mt-0.5">' + item[1] + '</p>' +
        '</div>';
    }).join('');

    const modal = document.createElement('div');
    modal.id = 'portal-help-modal';
    modal.className = 'fixed inset-0 z-[100] hidden items-center justify-center bg-black/40 p-4';
    modal.setAttribute('role', 'dialog');
    modal.setAttribute('aria-modal', 'true');
    modal.setAttribute('aria-labelledby', 'portal-help-title');
    modal.innerHTML =
      '<div class="w-full max-w-lg max-h-[85vh] overflow-y-auto rounded-xl bg-surface-container-lowest shadow-xl">' +
        '<div class="flex items-start justify-between gap-4 p-space-md border-b border-surface-container">' +
          '<div>' +
            '<h2 class="font-title-md text-title-md font-bold text-primary" id="portal-help-title">Help and simple words</h2>' +
            '<p class="font-body-sm text-body-sm text-on-surface-variant">Here is what the words on this screen mean.</p>' +
          '</div>' +
          '<button class="p-1 rounded-lg text-on-surface-variant hover:bg-surface-container" id="portal-help-close" type="button" aria-label="Close help">' +
            '<span class="material-symbols-outlined">close</span>' +
          '</button>' +
        '</div>' +
        '<div class="px-space-md">' + rows + '</div>' +
        '<div class="p-space-md">' +
          '<button class="w-full h-11 rounded-lg bg-secondary text-on-secondary font-body-md text-body-md font-semibold" id="portal-help-ok" type="button">Got it</button>' +
        '</div>' +
      '</div>';

    document.body.appendChild(modal);

    function closeHelp() {
      modal.classList.add('hidden');
      modal.classList.remove('flex');
    }

    modal.addEventListener('click', function (e) {
      if (e.target === modal) {
        closeHelp();
      }
    });
    modal.querySelector('#portal-help-close').addEventListener('click', closeHelp);
    modal.querySelector('#portal-help-ok').addEventListener('click', closeHelp);
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && !modal.classList.contains('hidden')) {
        closeHelp();
      }
    });
  }

  window.openPortalHelp = function () {
    buildHelpModal();
    const modal = document.getElementById('portal-help-modal');
    if (!modal) {
      return;
    }
    modal.classList.remove('hidden');
    modal.classList.add('flex');
    const closeBtn = modal.querySelector('#portal-help-close');
    if (closeBtn) {
      closeBtn.focus();
    }
  };

  function initProgressiveDisclosure() {
    if (document.getElementById('portal-tools')) {
      return;
    }

    const sections = document.querySelectorAll('[data-advanced-section]');
    let showAdvanced = false;
    try {
      showAdvanced = window.localStorage.getItem('biddutpao.advanced') === 'true';
    } catch (err) {
      showAdvanced = false;
    }
    if (sections.length) {
      document.body.classList.toggle('advanced-hidden', !showAdvanced);
    }

    const tools = document.createElement('div');
    tools.id = 'portal-tools';
    tools.className = 'fixed bottom-4 right-4 z-50 flex flex-col items-end gap-2';
    tools.innerHTML =
      '<button class="flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-surface-container-lowest text-on-surface shadow-md hover:bg-surface-container font-label-md text-label-md" id="portal-help-button" type="button">' +
        '<span class="material-symbols-outlined text-[18px] text-secondary">help</span> Help' +
      '</button>' +
      (sections.length
        ? '<button class="flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-primary-container text-on-primary shadow-md hover:opacity-95 font-label-md text-label-md" id="advanced-toggle" type="button">' +
            '<span class="material-symbols-outlined text-[18px]">tune</span>' +
            '<span id="advanced-toggle-text">' + (showAdvanced ? 'Hide technical details' : 'Show technical details') + '</span>' +
          '</button>'
        : '');

    document.body.appendChild(tools);
    tools.querySelector('#portal-help-button').addEventListener('click', window.openPortalHelp);

    const toggle = tools.querySelector('#advanced-toggle');
    if (toggle) {
      toggle.addEventListener('click', function () {
        showAdvanced = !showAdvanced;
        document.body.classList.toggle('advanced-hidden', !showAdvanced);
        const label = document.getElementById('advanced-toggle-text');
        if (label) {
          label.textContent = showAdvanced ? 'Hide technical details' : 'Show technical details';
        }
        try {
          window.localStorage.setItem('biddutpao.advanced', String(showAdvanced));
        } catch (err) {
          // ignore storage errors
        }
      });
    }
  }

  // ----- Shared sidebar (same look as the Home dashboard) -----
  const SIDEBAR_NAV = [
    {
      label: 'Home', href: '01_dashboard.html', dp: 'home', activeFor: ['01_dashboard.html'],
      icon: '<path d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" stroke-width="2.2"></path>'
    },
    {
      label: 'Marketplace', href: '02_marketplace.html', dp: 'marketplace', activeFor: ['02_marketplace.html'],
      icon: '<path d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" stroke-width="2"></path>'
    },
    {
      label: 'My Energy', href: '03_sell_electricity.html', dp: 'sell', activeFor: ['03_sell_electricity.html'],
      icon: '<path d="M13 10V3L4 14h7v7l9-11h-7z" stroke-width="2"></path>'
    },
    {
      label: 'Wallet', href: '05_wallet_escrow.html', dp: 'wallet', activeFor: ['05_wallet_escrow.html', '06_wallet_topup_modal.html'],
      icon: '<path d="M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z" stroke-width="2"></path>'
    },
    {
      label: 'Transactions', href: '04_live_trades.html', dp: 'trades', activeFor: ['04_live_trades.html', '07_receipt_modal.html'],
      icon: '<path d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" stroke-width="2"></path>'
    },
    {
      label: 'Settings', href: '08_user_profile.html', dp: 'profile', activeFor: ['08_user_profile.html', '09_converter_diagnostics.html'],
      icon: '<path d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" stroke-width="2"></path><path d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" stroke-width="2"></path>'
    }
  ];

  function sidebarItemClass(active) {
    return active
      ? 'flex items-center gap-3.5 px-4 py-3 rounded-full bg-emerald-50 text-emerald-800 font-semibold text-sm transition-all duration-200'
      : 'flex items-center gap-3.5 px-4 py-3 rounded-xl text-slate-500 hover:text-slate-900 hover:bg-slate-50 font-medium text-sm transition-all';
  }

  function buildSidebar() {
    if (document.getElementById('bp-sidebar')) {
      return;
    }
    if (document.querySelector('aside[data-purpose="sidebar"]')) {
      return;
    }
    const file = window.location.pathname.split('/').pop();
    const rail = document.createElement('aside');
    rail.id = 'bp-sidebar';
    rail.className = 'fixed inset-y-0 left-0 z-40 flex w-64 flex-col justify-between overflow-y-auto border-r border-slate-100 bg-white px-4 py-6 select-none shadow-[0_1px_8px_rgba(0,0,0,0.04)]';
    if (file === '06_wallet_topup_modal.html' || file === '07_receipt_modal.html') {
      rail.classList.add('z-[70]');
    }

    const navHtml = SIDEBAR_NAV.map(item => {
      const active = item.activeFor.indexOf(file) !== -1;
      const iconClass = active ? 'text-emerald-600' : 'text-slate-400';
      return '<a href="' + item.href + '" data-path="' + item.dp + '" title="' + item.label + '"' + (active ? ' aria-current="page"' : '') + ' class="' + sidebarItemClass(active) + '">'
        + '<svg class="w-5 h-5 ' + iconClass + '" fill="none" stroke="currentColor" viewBox="0 0 24 24" stroke-linecap="round" stroke-linejoin="round">' + item.icon + '</svg>'
        + '<span>' + item.label + '</span></a>';
    }).join('');

    rail.innerHTML =
      '<div class="space-y-8">'
      + '<div class="flex items-center gap-3 px-3 cursor-pointer" data-path="home">'
      + '<div class="w-10 h-10 rounded-xl bg-emerald-500 flex items-center justify-center text-white shadow-md shadow-emerald-500/20">'
      + '<svg class="w-6 h-6 stroke-current stroke-2 fill-none" stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24"><path d="M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1v-9.5z"></path><path class="stroke-white" d="M12.5 8.5L9.5 13h4l-2 5" fill="none"></path></svg>'
      + '</div>'
      + '<span class="text-2xl font-bold tracking-tight text-slate-900">BiddutPao</span></div>'
      + '<nav class="space-y-1.5" aria-label="Primary">' + navHtml + '</nav></div>'
      + '<div class="space-y-4 px-1">'
      + '<div class="relative overflow-hidden rounded-3xl bg-gradient-to-b from-[#e5f8f0] to-[#c7f1df] p-5 text-center flex flex-col items-center">'
      + '<div class="w-7 h-7 mb-2 text-emerald-700"><svg class="w-full h-full" fill="currentColor" viewBox="0 0 24 24"><path d="M17 8C8 10 5.9 16.17 3.82 21.34l1.89.66C7.5 17.5 9.5 13.5 17 12V8m0-6C9.5 2 4 7.5 4 15c0 1.25.21 2.45.59 3.58C6.91 13.84 9.94 10 17 9V2m0 0a9 9 0 0 1 9 9c0 4.97-4.03 9-9 9v-2a7 7 0 0 0 7-7 7 7 0 0 0-7-7V2z"></path></svg></div>'
      + '<h4 class="text-emerald-950 font-bold text-sm leading-tight px-2 mb-6">Greener<br/>Bangladesh<br/>Together</h4>'
      + '<div class="w-full flex items-end justify-center h-20 -mb-2 opacity-85"><svg class="w-full h-full" viewBox="0 0 160 100"><polygon fill="#047857" opacity="0.9" points="80,5 74,90 86,90"></polygon><polygon fill="#059669" opacity="0.6" points="80,18 67,90 93,90"></polygon><polygon fill="#10b981" opacity="0.45" points="80,32 58,90 102,90"></polygon><polygon fill="#34d399" opacity="0.35" points="80,48 48,90 112,90"></polygon><circle cx="30" cy="95" fill="#10b981" opacity="0.4" r="30"></circle><circle cx="130" cy="95" fill="#10b981" opacity="0.4" r="35"></circle><circle cx="80" cy="98" fill="#059669" opacity="0.3" r="40"></circle></svg></div></div>'
      + '<div class="text-center text-xs text-slate-400 font-medium tracking-wide">v1.0.0</div>'
      + '</div>';

    document.body.prepend(rail);

    // Offset page content so nothing hides under the rail
    const shell = document.body.querySelector(':scope > div');
    if (shell) {
      shell.classList.add('pl-64');
    }
    const header = document.querySelector('header');
    if (header) {
      header.classList.remove('left-0');
      header.classList.add('left-64');
    }
  }

  initProgressiveDisclosure();
  buildSidebar();
})();
