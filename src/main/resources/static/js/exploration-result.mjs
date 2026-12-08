import { itemIcon } from './item-icons.mjs';
const icons = { 1:'🔩', 2:'⚙️', 3:'🔌', 4:'💾', 5:'🧩', 6:'🛞', 7:'🔋', 8:'▤', 9:'🧱', 10:'📡' };

export function explorationRewardItems(receipt) {
  const loot = receipt?.loot;
  const items = (loot?.materials || []).filter(m => m.collectedQuantity > 0).map(m =>
    ({ name: m.name, quantity: m.collectedQuantity, materialId:m.materialId, icon: icons[m.materialId] || '🔧', unit: '개' }));
  if (loot?.cleanerAdded > 0) items.push({ name: '세척액', quantity: loot.cleanerAdded, icon: '🧴', unit: '회분' });
  return items;
}

export function createExplorationResultView(root, context) {
  const abort = new AbortController();
  root.innerHTML = `<section class="se-receipt" aria-label="획득 결과">
    <header class="se-receipt__header"><p class="se-receipt__eyebrow">SCAVENGE REPORT</p><h3 class="se-receipt__title">탐색 완료</h3><p class="se-receipt__location"></p></header>
    <div class="se-receipt__items"></div>
    <p class="se-receipt__empty" hidden>가져온 물품이 없습니다. 빈손이어도 탐색 시간과 체력은 소모됩니다.</p>
    <div class="se-receipt__details"><p class="se-receipt__left"></p><p class="se-receipt__caps"></p><p class="se-receipt__message"></p></div>
    <button class="se-receipt__confirm" type="button">확인</button>
  </section>`;
  const find = name => root.querySelector('.se-receipt__' + name);
  find('confirm').addEventListener('click', () => { void context.dispatch({ type: 'ACK_EXPLORATION_RESULT' }); }, { signal: abort.signal });
  return {
    render(screen, flags) {
      const panel = context.getPanel(), receipt = panel?.receipt;
      find('confirm').disabled = flags.busy || flags.hasPending || !receipt;
      if (!receipt) { find('message').textContent = '확인할 탐색 결과가 없습니다.'; return; }
      const location = screen?.locations.find(l=>l.locationId===panel.locationId);
      find('location').textContent = (location?.name || '탐색 지역') + ' · 이번에 가져온 물품';
      const items = explorationRewardItems(receipt), list = find('items'); list.replaceChildren();
      for (const item of items) {
        const tile = document.createElement('article'); tile.className = 'se-receipt__item'; tile.dataset.kind = item.materialId ? 'material' : 'supply';
        const icon = document.createElement('span'); icon.className = 'se-receipt__icon'; icon.append(itemIcon(item.materialId || 'cleaner')); icon.setAttribute('aria-hidden','true');
        const count = document.createElement('strong'); count.className = 'se-receipt__count'; count.textContent = '×' + item.quantity;
        const name = document.createElement('span'); name.className = 'se-receipt__name'; name.textContent = item.name;
        const kind=document.createElement('small');kind.className='se-receipt__kind';kind.textContent=item.materialId?'재료 · 미세척':item.unit==='회분'?'세척 보급품':'보급품';
        tile.append(icon, count, name, kind); list.append(tile);
      }
      find('empty').hidden = items.length > 0;
      const left = (receipt.loot?.materials || []).filter(m => m.quantity > m.collectedQuantity).map(m => m.name + ' ' + (m.quantity-m.collectedQuantity) + '개');
      find('left').textContent = left.length ? '공간이 부족해 남긴 재료 · ' + left.join(' / ') : '';
      const caps = [], loot = receipt.loot;
      if (loot?.cleanerFound && !loot.cleanerAdded) caps.push('세척액 통이 가득 차 추가하지 못했습니다.');
      find('caps').textContent = caps.join(' ');
      find('message').textContent = receipt.message;
      find('confirm').textContent = screen?.state.status !== 'RUNNING' ? '확인 · 최종 결과 보기' : '확인';
    },
    destroy() { abort.abort(); root.replaceChildren(); }
  };
}
