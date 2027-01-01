import { convertToParamMap } from '@angular/router';
import { readQuery, writeQuery } from './library-query';

describe('library query', () => {
  it('reads what it has written', () => {
    const query = { title: 'zelda', status: 'PLAYING', platform: 'PC', sort: 'RATING', page: 2 };

    expect(readQuery(convertToParamMap(writeQuery(query as never)))).toEqual(query);
  });

  //--------------------------------------------------------------------------------
  it('ignores the unknown values of the address', () => {
    const params = { statut: 'LOST', plateforme: 'toString', tri: 'password', page: '-3' };

    expect(readQuery(convertToParamMap(params))).toEqual({
      title: '',
      status: '',
      platform: '',
      sort: 'TITLE',
      page: 0,
    });
  });
});
