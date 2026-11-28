(function () {
  'use strict';

  function prosumerId() {
    if (window.BIDDUTPAO_PROSUMER_ID) return window.BIDDUTPAO_PROSUMER_ID;
    try {
      if (window.parent && window.parent !== window && window.parent.BIDDUTPAO_PROSUMER_ID) {
        return window.parent.BIDDUTPAO_PROSUMER_ID;
      }
    } catch (e) { /* cross-origin guard */ }
    var el = document.querySelector('[data-prosumer-id]');
    if (el) return el.getAttribute('data-prosumer-id');
    return 1;
  }

  function fmt(amount) {
    var n = Number(amount);
    if (isNaN(n)) n = 0;
    return '\u09F3' + n.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }

  function readCookie(name) {
    var match = document.cookie.match(new RegExp('(?:^|; )' + name + '=([^;]*)'));
    return match ? decodeURIComponent(match[1]) : null;
  }

  async function request(method, url, body) {
    var options = { method: method, headers: { Accept: 'application/json' }, credentials: 'same-origin' };
    if (body !== undefined && body !== null) {
      options.headers['Content-Type'] = 'application/json';
      options.body = JSON.stringify(body);
    }
    if (method !== 'GET' && method !== 'HEAD' && method !== 'OPTIONS') {
      var csrf = readCookie('XSRF-TOKEN');
      if (csrf) options.headers['X-XSRF-TOKEN'] = csrf;
    }
    var res = await fetch(url, options);
    var text = await res.text();
    var payload = null;
    if (text) {
      try { payload = JSON.parse(text); } catch (e) { payload = text; }
    }
    if (!res.ok) {
      var message = (payload && (payload.message || payload.error)) || res.statusText || ('HTTP ' + res.status);
      var err = new Error(message);
      err.status = res.status;
      err.payload = payload;
      throw err;
    }
    return payload;
  }

  var api = {
    prosumerId: prosumerId,
    fmt: fmt,
    get: function (url) { return request('GET', url); },
    post: function (url, body) { return request('POST', url, body); },

    listings: function (params) {
      var qs = params ? '?' + new URLSearchParams(params).toString() : '';
      return request('GET', '/api/listings' + qs);
    },
    createListing: function (payload) {
      return request('POST', '/api/listings?prosumerId=' + encodeURIComponent(prosumerId()), payload);
    },
    cancelListing: function (listingId) {
      return request('POST', '/api/listings/' + encodeURIComponent(listingId)
        + '/cancel?prosumerId=' + encodeURIComponent(prosumerId()));
    },

    buy: function (listingId, requestedKwh) {
      return request('POST', '/api/trades/buy?buyerId=' + encodeURIComponent(prosumerId()),
        { listingId: Number(listingId), requestedKwh: Number(requestedKwh) });
    },
    activeTrades: function () { return request('GET', '/api/trades/active'); },
    receipts: function () {
      return request('GET', '/api/trades/receipts?prosumerId=' + encodeURIComponent(prosumerId()));
    },
    receipt: function (tradeId) { return request('GET', '/api/trades/' + encodeURIComponent(tradeId) + '/receipt'); },
    settle: function (tradeId) { return request('POST', '/api/trades/' + encodeURIComponent(tradeId) + '/settle'); },
    refund: function (tradeId, amount) {
      return request('POST', '/api/trades/' + encodeURIComponent(tradeId) + '/refund', { amount: Number(amount) });
    },

    topUp: function (amount, paymentRail) {
      return request('POST', '/api/wallet/topup?prosumerId=' + encodeURIComponent(prosumerId()),
        { amount: Number(amount), paymentRail: paymentRail || 'BKASH' });
    },
    withdraw: function (amount) {
      return request('POST', '/api/wallet/withdraw?prosumerId=' + encodeURIComponent(prosumerId()),
        { amount: Number(amount) });
    },
    ledger: function () {
      return request('GET', '/api/wallet/ledger?prosumerId=' + encodeURIComponent(prosumerId()));
    },

    telemetry: function (nodeId) {
      return request('GET', '/api/telemetry/' + encodeURIComponent(nodeId));
    },
    prosumer: function (id) {
      return request('GET', '/api/prosumers/' + encodeURIComponent(id || prosumerId()));
    },
    prosumerByNode: function (nodeId) {
      return request('GET', '/api/prosumers/by-node/' + encodeURIComponent(nodeId));
    }
  };

  window.BiddutPao = api;
  window.BiddutPaoApi = api;
})();
