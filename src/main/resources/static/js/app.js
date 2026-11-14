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
          : '/screens/07_receipt_modal.html';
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

  // ----- Shared sidebar (injected on every screen) -----
  const SIDEBAR_NAV = [
    {
      section: 'Your energy',
      items: [
        { label: 'Overview', icon: 'home', href: '01_dashboard.html', dp: 'overview' },
        { label: 'Buy electricity', icon: 'shopping_cart', href: '02_marketplace.html', dp: 'buy' },
        { label: 'Sell electricity', icon: 'solar_power', href: '03_sell_electricity.html', dp: 'sell' },
        { label: 'My orders', icon: 'list_alt', href: '04_live_trades.html', dp: 'orders' }
      ]
    },
    {
      section: 'Money',
      items: [
        { label: 'Wallet & escrow', icon: 'account_balance_wallet', href: '05_wallet_escrow.html', dp: 'wallet' },
        { label: 'Top up', icon: 'add_circle', href: '06_wallet_topup_modal.html', dp: 'topup' },
        { label: 'Receipts & documents', icon: 'receipt_long', href: '07_receipt_modal.html', dp: 'receipts' }
      ]
    },
    {
      section: 'Hardware',
      items: [
        { label: 'Device health', icon: 'health_and_safety', href: '09_converter_diagnostics.html', dp: 'device' },
        { label: 'Profile & settings', icon: 'manage_accounts', href: '08_user_profile.html', dp: 'profile' }
      ]
    }
  ];

  function sidebarItemClass(active) {
    return active
      ? 'group flex items-center gap-3 rounded-lg px-3 py-2.5 font-body-md text-body-md bg-primary-container text-on-primary font-semibold shadow-sm transition-all'
      : 'group flex items-center gap-3 rounded-lg px-3 py-2.5 font-body-md text-body-md text-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-all';
  }

  function showSidebarToast(message) {
    let toast = document.getElementById('bp-sidebar-toast');
    if (!toast) {
      toast = document.createElement('div');
      toast.id = 'bp-sidebar-toast';
      toast.className = 'fixed bottom-5 left-4 z-[80] max-w-xs rounded-lg bg-surface-container-lowest px-space-md py-2.5 font-body-sm text-body-sm text-on-surface shadow-xl transition-all duration-300 opacity-0 pointer-events-none';
      document.body.appendChild(toast);
    }
    toast.textContent = message;
    requestAnimationFrame(() => toast.classList.remove('opacity-0', 'pointer-events-none'));
    clearTimeout(showSidebarToast._timer);
    showSidebarToast._timer = setTimeout(() => toast.classList.add('opacity-0', 'pointer-events-none'), 2600);
  }

  function buildSidebar() {
    if (document.getElementById('bp-sidebar')) {
      return;
    }
    const file = window.location.pathname.split('/').pop();
    const rail = document.createElement('aside');
    rail.id = 'bp-sidebar';
    rail.className = 'fixed left-0 top-0 z-40 flex h-full w-16 flex-col border-r border-outline-variant/60 bg-surface-container-lowest shadow-[0_1px_8px_rgba(0,0,0,0.06)] lg:w-64';
    if (file === '06_wallet_topup_modal.html' || file === '07_receipt_modal.html') {
      rail.classList.add('z-[70]');
    }

    let navHtml = '';
    SIDEBAR_NAV.forEach(group => {
      navHtml += '<div><p class="hidden px-3 pb-1 pt-2 font-label-sm text-label-sm font-semibold uppercase tracking-wider text-on-surface-variant lg:block">' + group.section + '</p>';
      navHtml += '<ul class="space-y-0.5">';
      group.items.forEach(item => {
        const active = item.href === file;
        navHtml += '<li><a href="' + item.href + '" data-path="' + item.dp + '" title="' + item.label + '"' + (active ? ' aria-current="page"' : '') + ' class="' + sidebarItemClass(active) + '">'
          + '<span class="material-symbols-outlined shrink-0 text-[20px]">' + item.icon + '</span>'
          + '<span class="hidden truncate lg:inline">' + item.label + '</span></a></li>';
      });
      navHtml += '</ul></div>';
    });

    rail.innerHTML =
      '<div class="flex h-16 shrink-0 items-center gap-3 border-b border-outline-variant/60 px-3 lg:px-space-md">'
      + '<div class="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-secondary-container text-on-secondary-container shadow-sm"><span class="material-symbols-outlined text-[20px]">bolt</span></div>'
      + '<div class="hidden min-w-0 lg:block"><p class="truncate font-title-md text-title-md font-bold text-primary">Biddut Pao</p>'
      + '<p class="truncate font-label-sm text-label-sm text-on-surface-variant">Peer-to-peer energy</p></div></div>'
      + '<nav class="flex-1 space-y-3 overflow-y-auto px-2 py-3 lg:px-space-sm" aria-label="Primary">' + navHtml + '</nav>'
      + '<div class="shrink-0 space-y-2 border-t border-outline-variant/60 p-2 lg:p-space-sm">'
      + '<div class="hidden rounded-lg bg-surface-container p-2.5 lg:block">'
      + '<div class="flex items-center gap-1.5 font-label-sm text-label-sm font-semibold text-secondary"><span class="w-1.5 h-1.5 rounded-full bg-secondary animate-pulse"></span>Grid connected</div>'
      + '<p class="mt-0.5 font-body-sm text-body-sm text-on-surface-variant">Node BP-4821 &bull; 50.02 Hz</p></div>'
      + '<div class="flex items-center justify-between gap-1">'
      + '<button id="bp-help-btn" type="button" title="Help" class="flex flex-1 items-center justify-center gap-2 rounded-lg px-2 py-2 font-label-md text-label-md text-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-all"><span class="material-symbols-outlined text-[20px]">help_outline</span><span class="hidden lg:inline">Help</span></button>'
      + '<a id="bp-settings-btn" href="08_user_profile.html" data-path="settings" title="Settings" class="flex flex-1 items-center justify-center gap-2 rounded-lg px-2 py-2 font-label-md text-label-md text-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-all"><span class="material-symbols-outlined text-[20px]">settings</span><span class="hidden lg:inline">Settings</span></a>'
      + '<button id="bp-logout-btn" type="button" title="Log out" class="flex flex-1 items-center justify-center gap-2 rounded-lg px-2 py-2 font-label-md text-label-md text-on-surface-variant hover:bg-error-container hover:text-on-error-container transition-all"><span class="material-symbols-outlined text-[20px]">logout</span><span class="hidden lg:inline">Log out</span></button>'
      + '</div></div>';

    document.body.prepend(rail);

    // Offset page content so nothing hides under the rail
    const shell = document.body.querySelector(':scope > div');
    if (shell) {
      shell.classList.add('pl-16', 'lg:pl-64');
    }
    const header = document.querySelector('header');
    if (header) {
      header.classList.remove('left-0');
      header.classList.add('left-16', 'lg:left-64');
    }

    const helpBtn = document.getElementById('bp-help-btn');
    if (helpBtn) {
      helpBtn.addEventListener('click', () => {
        if (typeof window.openPortalHelp === 'function') {
          window.openPortalHelp();
        }
      });
    }
    const logoutBtn = document.getElementById('bp-logout-btn');
    if (logoutBtn) {
      logoutBtn.addEventListener('click', () => showSidebarToast('Demo build: you stay signed in as Rahim Ahmed (BP-4821).'));
    }
    if (file === '08_user_profile.html') {
      const settingsBtn = document.getElementById('bp-settings-btn');
      if (settingsBtn) {
        settingsBtn.classList.remove('text-on-surface-variant', 'hover:bg-surface-container', 'hover:text-on-surface');
        settingsBtn.classList.add('bg-primary-container', 'text-on-primary', 'font-semibold', 'shadow-sm');
        settingsBtn.setAttribute('aria-current', 'page');
      }
    }
  }

  initProgressiveDisclosure();
  buildSidebar();
})();
